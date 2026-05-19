package rs.ac.uns.ftn.springsecurityexample.service.semantic;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import rs.ac.uns.ftn.springsecurityexample.config.SemanticSearchProperties;
import rs.ac.uns.ftn.springsecurityexample.dto.LiteratureReindexResponse;
import rs.ac.uns.ftn.springsecurityexample.dto.LiteratureSearchResponse;
import rs.ac.uns.ftn.springsecurityexample.dto.LiteratureSearchResultResponse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class LiteratureSearchService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LiteratureSearchService.class);
    private static final Pattern YEAR_PATTERN = Pattern.compile("\\b(19\\d{2}|20\\d{2})\\b");
    private static final Pattern VECTOR_DIMENSION_PATTERN = Pattern.compile("vector\\((\\d+)\\)");

    private final JdbcTemplate jdbcTemplate;
    private final SemanticSearchProperties properties;
    private final PythonEmbeddingClient embeddingClient;
    private final LiteratureSummaryClient literatureSummaryClient;

    public LiteratureSearchService(
            JdbcTemplate jdbcTemplate,
            SemanticSearchProperties properties,
            PythonEmbeddingClient embeddingClient,
            LiteratureSummaryClient literatureSummaryClient
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.properties = properties;
        this.embeddingClient = embeddingClient;
        this.literatureSummaryClient = literatureSummaryClient;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void autoIndexOnStartup() {
        if (!properties.isEnabled() || !properties.isAutoIndexOnStartup()) {
            return;
        }

        if (!isPostgresDatabase()) {
            LOGGER.info("Semantička pretraga je preskočena jer aktivna baza nije PostgreSQL.");
            return;
        }

        if (!embeddingClient.isConfigured()) {
            LOGGER.info("Semantička pretraga je omogućena, ali URL lokalnog embedding servisa nije podešen. Indeksiranje je preskočeno.");
            return;
        }

        try {
            LiteratureReindexResponse response = reindex();
            LOGGER.info("Indeksiranje literature završeno. Dokumenti: {}, chunkovi: {}, preskočeno: {}",
                    response.getDocumentsIndexed(), response.getChunksIndexed(), response.getDocumentsSkipped());
        } catch (Exception ex) {
            LOGGER.error("Neuspešno automatsko indeksiranje literature.", ex);
        }
    }

    public LiteratureSearchResponse search(String query) {
        assertSearchAvailable();
        initializeSchema();

        String normalizedQuery = normalize(query);
        if (normalizedQuery.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pitanje za pretragu je obavezno.");
        }

        if (countChunks() == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Nijedan rad još nije indeksiran. Pokreni reindeksiranje nakon pokretanja lokalnog embedding servisa.");
        }

        List<Double> queryEmbedding = embeddingClient.embed(formatQueryForEmbedding(normalizedQuery));
        String vectorLiteral = toVectorLiteral(queryEmbedding);
        int currentYear = LocalDate.now().getYear();
        int recencyWindow = Math.max(1, properties.getRecencyWindowYears());

        String sql = """
                SELECT d.title,
                       d.file_name,
                       d.source_path,
                       d.publication_year,
                       c.chunk_text,
                       1 - (c.embedding <=> CAST(? AS vector)) AS similarity,
                       CASE
                           WHEN d.publication_year IS NULL THEN 0
                           ELSE GREATEST(d.publication_year - ?, 0)::double precision / ?
                       END AS recency_bonus,
                       (1 - (c.embedding <=> CAST(? AS vector))) +
                       (? * CASE
                               WHEN d.publication_year IS NULL THEN 0
                               ELSE GREATEST(d.publication_year - ?, 0)::double precision / ?
                           END) AS ranking_score
                FROM literature_chunk c
                JOIN literature_document d ON d.id = c.document_id
                ORDER BY ranking_score DESC
                LIMIT ?
                """;

        int oldestWeightedYear = currentYear - recencyWindow;
        List<LiteratureSearchResultResponse> results = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> mapSearchResult(rs),
                vectorLiteral,
                oldestWeightedYear,
                recencyWindow,
                vectorLiteral,
                properties.getRecencyBoost(),
                oldestWeightedYear,
                recencyWindow,
                properties.getMaxResults()
        );

        LiteratureSummaryClient.SummaryResult summaryResult = literatureSummaryClient.summarize(normalizedQuery, results);
        return new LiteratureSearchResponse(
                normalizedQuery,
                summaryResult.summary(),
                summaryResult.model(),
                summaryResult.generated(),
                results
        );
    }

    public LiteratureReindexResponse reindex() {
        assertSearchAvailable();
        initializeSchema();
        if (isFullReindexRequired()) {
            LOGGER.info("Detektovana je promena embedding modela ili dimenzije. Radi se pun reindex literature.");
            clearAllIndexedLiterature();
        }

        Path papersDirectory = resolvePapersDirectory();
        if (!Files.isDirectory(papersDirectory)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Folder sa radovima nije pronađen: " + papersDirectory.toAbsolutePath());
        }

        try (Stream<Path> stream = Files.walk(papersDirectory)) {
            List<Path> pdfFiles = stream
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".pdf"))
                    .sorted(Comparator.comparing(Path::toString))
                    .toList();

            syncDeletedFiles(papersDirectory, pdfFiles);

            int indexedDocuments = 0;
            int indexedChunks = 0;
            int skippedDocuments = 0;

            for (Path pdfFile : pdfFiles) {
                ProcessedDocument document = processPdf(papersDirectory, pdfFile);
                if (document == null) {
                    skippedDocuments++;
                    continue;
                }

                ExistingDocument existingDocument = findExistingDocument(document.sourcePath());
                if (existingDocument != null && Objects.equals(existingDocument.checksum(), document.checksum())) {
                    skippedDocuments++;
                    continue;
                }

                if (existingDocument != null) {
                    deleteDocument(existingDocument.id());
                }

                List<String> chunks = splitIntoChunks(document.text());
                if (chunks.isEmpty()) {
                    skippedDocuments++;
                    continue;
                }

                List<List<Double>> embeddings = embedChunks(chunks);
                long documentId = insertDocument(document);
                insertChunks(documentId, chunks, embeddings);

                indexedDocuments++;
                indexedChunks += chunks.size();
            }

            updateIndexMetadata();
            return new LiteratureReindexResponse(indexedDocuments, indexedChunks, skippedDocuments);
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Greška pri čitanju foldera sa naučnim radovima.", ex);
        }
    }

    private void assertSearchAvailable() {
        if (!properties.isEnabled()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Semantička pretraga je isključena.");
        }
        if (!isPostgresDatabase()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Semantička pretraga zahteva PostgreSQL bazu sa pgvector ekstenzijom.");
        }
        if (!embeddingClient.isConfigured()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "URL lokalnog embedding servisa nije podešen. Bez njega nije moguće generisati embedding-e.");
        }
    }

    private boolean isPostgresDatabase() {
        try {
            String dbName = jdbcTemplate.queryForObject("SELECT version()", String.class);
            return dbName != null && dbName.toLowerCase(Locale.ROOT).contains("postgresql");
        } catch (Exception ex) {
            return false;
        }
    }

    private void initializeSchema() {
        jdbcTemplate.execute("CREATE EXTENSION IF NOT EXISTS vector");
        recreateTablesIfDimensionChanged();
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS literature_document (
                    id BIGSERIAL PRIMARY KEY,
                    file_name VARCHAR(255) NOT NULL,
                    source_path VARCHAR(500) NOT NULL UNIQUE,
                    title VARCHAR(500) NOT NULL,
                    publication_year INTEGER,
                    checksum VARCHAR(64) NOT NULL,
                    imported_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                )
                """);
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS literature_chunk (
                    id BIGSERIAL PRIMARY KEY,
                    document_id BIGINT NOT NULL REFERENCES literature_document(id) ON DELETE CASCADE,
                    chunk_index INTEGER NOT NULL,
                    chunk_text TEXT NOT NULL,
                    embedding vector(%d) NOT NULL,
                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    UNIQUE(document_id, chunk_index)
                )
                """.formatted(properties.getEmbeddingDimension()));
        jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_literature_document_year ON literature_document(publication_year)");
        jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_literature_chunk_document ON literature_chunk(document_id)");
        jdbcTemplate.execute("""
                CREATE INDEX IF NOT EXISTS idx_literature_chunk_embedding
                ON literature_chunk USING ivfflat (embedding vector_cosine_ops)
                WITH (lists = 100)
                """);
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS literature_index_metadata (
                    meta_key VARCHAR(120) PRIMARY KEY,
                    meta_value VARCHAR(500) NOT NULL
                )
                """);
    }

    private Path resolvePapersDirectory() {
        return Paths.get(properties.getPapersDirectory()).normalize().toAbsolutePath();
    }

    private void syncDeletedFiles(Path papersDirectory, List<Path> pdfFiles) {
        Set<String> activePaths = pdfFiles.stream()
                .map(path -> papersDirectory.relativize(path).toString())
                .collect(Collectors.toCollection(LinkedHashSet::new));

        List<String> indexedPaths = jdbcTemplate.query(
                "SELECT source_path FROM literature_document",
                (rs, rowNum) -> rs.getString("source_path")
        );

        for (String indexedPath : indexedPaths) {
            if (!activePaths.contains(indexedPath)) {
                ExistingDocument existingDocument = findExistingDocument(indexedPath);
                if (existingDocument != null) {
                    deleteDocument(existingDocument.id());
                }
            }
        }
    }

    private ProcessedDocument processPdf(Path papersDirectory, Path pdfFile) {
        try (PDDocument document = Loader.loadPDF(pdfFile.toFile())) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = normalize(stripper.getText(document));
            if (text.isBlank()) {
                LOGGER.warn("Preskačem prazan ili nečitljiv PDF: {}", pdfFile);
                return null;
            }

            PDDocumentInformation info = document.getDocumentInformation();
            String title = extractTitle(pdfFile, info, text);
            Integer publicationYear = inferPublicationYear(pdfFile, info, title, text);
            String checksum = sha256(Files.readAllBytes(pdfFile));
            String sourcePath = papersDirectory.relativize(pdfFile).toString();

            return new ProcessedDocument(
                    pdfFile.getFileName().toString(),
                    sourcePath,
                    title,
                    publicationYear,
                    checksum,
                    text
            );
        } catch (IOException ex) {
            LOGGER.warn("Neuspešna obrada PDF fajla {}: {}", pdfFile, ex.getMessage());
            return null;
        }
    }

    private String extractTitle(Path pdfFile, PDDocumentInformation info, String text) {
        if (info != null && info.getTitle() != null && !info.getTitle().isBlank()) {
            return info.getTitle().trim();
        }

        String firstSentence = Arrays.stream(text.split("(?<=[.!?])\\s+"))
                .map(String::trim)
                .filter(value -> value.length() > 20)
                .findFirst()
                .orElse("");
        if (!firstSentence.isBlank() && firstSentence.length() <= 220) {
            return firstSentence;
        }

        String fileName = pdfFile.getFileName().toString().replace(".pdf", "");
        return fileName.replace('-', ' ').replace('_', ' ').trim();
    }

    private Integer inferPublicationYear(Path pdfFile, PDDocumentInformation info, String title, String text) {
        List<String> candidates = new ArrayList<>();
        candidates.add(pdfFile.getFileName().toString());
        candidates.add(title);
        if (info != null && info.getCreationDate() != null) {
            candidates.add(String.valueOf(info.getCreationDate().get(java.util.Calendar.YEAR)));
        }
        if (info != null && info.getModificationDate() != null) {
            candidates.add(String.valueOf(info.getModificationDate().get(java.util.Calendar.YEAR)));
        }
        candidates.add(text.substring(0, Math.min(text.length(), 2000)));

        int currentYear = LocalDate.now().getYear();
        Integer best = null;
        for (String candidate : candidates) {
            if (candidate == null || candidate.isBlank()) {
                continue;
            }
            Matcher matcher = YEAR_PATTERN.matcher(candidate);
            while (matcher.find()) {
                int year = Integer.parseInt(matcher.group(1));
                if (year >= 1950 && year <= currentYear + 1) {
                    best = best == null ? year : Math.max(best, year);
                }
            }
        }
        return best;
    }

    private List<String> splitIntoChunks(String text) {
        String normalized = normalize(text);
        if (normalized.isBlank()) {
            return List.of();
        }

        int chunkSize = Math.max(300, properties.getChunkSize());
        int overlap = Math.max(0, Math.min(properties.getChunkOverlap(), chunkSize / 2));
        List<String> chunks = new ArrayList<>();
        int start = 0;

        while (start < normalized.length()) {
            int candidateEnd = Math.min(start + chunkSize, normalized.length());
            int end = candidateEnd;
            if (candidateEnd < normalized.length()) {
                int breakpoint = findBreakpoint(normalized, start, candidateEnd);
                if (breakpoint > start) {
                    end = breakpoint;
                }
            }

            String chunk = normalized.substring(start, end).trim();
            if (!chunk.isBlank()) {
                chunks.add(chunk);
            }

            if (end >= normalized.length()) {
                break;
            }

            int nextStart = Math.max(0, end - overlap);
            if (nextStart <= start) {
                nextStart = end;
            }
            start = nextStart;
        }

        return chunks;
    }

    private int findBreakpoint(String text, int start, int candidateEnd) {
        int minBreakpoint = start + (int) (properties.getChunkSize() * 0.65);
        for (int i = candidateEnd; i > minBreakpoint; i--) {
            char current = text.charAt(i - 1);
            if (current == '.' || current == '!' || current == '?' || Character.isWhitespace(current)) {
                return i;
            }
        }
        return candidateEnd;
    }

    private List<List<Double>> embedChunks(List<String> chunks) {
        List<List<Double>> embeddings = new ArrayList<>();
        int batchSize = 24;
        for (int index = 0; index < chunks.size(); index += batchSize) {
            int end = Math.min(index + batchSize, chunks.size());
            List<String> preparedBatch = chunks.subList(index, end).stream()
                    .map(this::formatPassageForEmbedding)
                    .toList();
            embeddings.addAll(embeddingClient.embedBatch(preparedBatch));
        }
        return embeddings;
    }

    private String formatQueryForEmbedding(String query) {
        return properties.getQueryPrefix() + query;
    }

    private String formatPassageForEmbedding(String chunk) {
        return properties.getPassagePrefix() + chunk;
    }

    private ExistingDocument findExistingDocument(String sourcePath) {
        List<ExistingDocument> documents = jdbcTemplate.query(
                "SELECT id, checksum FROM literature_document WHERE source_path = ?",
                (rs, rowNum) -> new ExistingDocument(rs.getLong("id"), rs.getString("checksum")),
                sourcePath
        );
        return documents.isEmpty() ? null : documents.get(0);
    }

    private void deleteDocument(long documentId) {
        jdbcTemplate.update("DELETE FROM literature_document WHERE id = ?", documentId);
    }

    private long insertDocument(ProcessedDocument document) {
        jdbcTemplate.update(
                """
                        INSERT INTO literature_document (file_name, source_path, title, publication_year, checksum)
                        VALUES (?, ?, ?, ?, ?)
                        """,
                document.fileName(),
                document.sourcePath(),
                document.title(),
                document.publicationYear(),
                document.checksum()
        );

        Long id = jdbcTemplate.queryForObject(
                "SELECT id FROM literature_document WHERE source_path = ?",
                Long.class,
                document.sourcePath()
        );
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Neuspešno čuvanje metapodataka o indeksiranom radu.");
        }
        return id;
    }

    private void insertChunks(long documentId, List<String> chunks, List<List<Double>> embeddings) {
        for (int index = 0; index < chunks.size(); index++) {
            jdbcTemplate.update(
                    """
                            INSERT INTO literature_chunk (document_id, chunk_index, chunk_text, embedding)
                            VALUES (?, ?, ?, CAST(? AS vector))
                            """,
                    documentId,
                    index,
                    chunks.get(index),
                    toVectorLiteral(embeddings.get(index))
            );
        }
    }

    private int countChunks() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM literature_chunk", Integer.class);
        return count == null ? 0 : count;
    }

    private LiteratureSearchResultResponse mapSearchResult(ResultSet rs) throws SQLException {
        LiteratureSearchResultResponse response = new LiteratureSearchResultResponse();
        response.setTitle(rs.getString("title"));
        response.setFileName(rs.getString("file_name"));
        response.setSourcePath(rs.getString("source_path"));
        response.setPublicationYear((Integer) rs.getObject("publication_year"));
        response.setExcerpt(rs.getString("chunk_text"));
        response.setSimilarity(round(rs.getDouble("similarity")));
        response.setRecencyBoost(round(rs.getDouble("recency_bonus")));
        response.setRankingScore(round(rs.getDouble("ranking_score")));
        return response;
    }

    private String toVectorLiteral(List<Double> embedding) {
        return embedding.stream()
                .map(value -> String.format(Locale.US, "%.10f", value))
                .collect(Collectors.joining(",", "[", "]"));
    }

    private double round(double value) {
        return Math.round(value * 10000d) / 10000d;
    }

    private void recreateTablesIfDimensionChanged() {
        List<String> types = jdbcTemplate.query(
                """
                        SELECT format_type(a.atttypid, a.atttypmod) AS embedding_type
                        FROM pg_attribute a
                        JOIN pg_class c ON c.oid = a.attrelid
                        WHERE c.relname = 'literature_chunk'
                          AND a.attname = 'embedding'
                          AND NOT a.attisdropped
                        """,
                (rs, rowNum) -> rs.getString("embedding_type")
        );
        if (types.isEmpty()) {
            return;
        }

        Matcher matcher = VECTOR_DIMENSION_PATTERN.matcher(types.get(0));
        if (!matcher.find()) {
            return;
        }

        int currentDimension = Integer.parseInt(matcher.group(1));
        if (currentDimension == properties.getEmbeddingDimension()) {
            return;
        }

        LOGGER.info("Menjam pgvector dimenziju sa {} na {} i brišem stari indeks literature.",
                currentDimension, properties.getEmbeddingDimension());
        jdbcTemplate.execute("DROP TABLE IF EXISTS literature_chunk");
        jdbcTemplate.execute("DROP TABLE IF EXISTS literature_document");
        jdbcTemplate.execute("DROP TABLE IF EXISTS literature_index_metadata");
    }

    private boolean isFullReindexRequired() {
        String dimension = getMetadataValue("embedding_dimension");
        String model = getMetadataValue("embedding_model");
        String queryPrefix = getMetadataValue("query_prefix");
        String passagePrefix = getMetadataValue("passage_prefix");

        return dimension == null
                || model == null
                || queryPrefix == null
                || passagePrefix == null
                || !dimension.equals(String.valueOf(properties.getEmbeddingDimension()))
                || !model.equals(properties.getEmbeddingModel())
                || !queryPrefix.equals(properties.getQueryPrefix())
                || !passagePrefix.equals(properties.getPassagePrefix());
    }

    private void clearAllIndexedLiterature() {
        jdbcTemplate.execute("DELETE FROM literature_chunk");
        jdbcTemplate.execute("DELETE FROM literature_document");
        jdbcTemplate.execute("DELETE FROM literature_index_metadata");
    }

    private void updateIndexMetadata() {
        upsertMetadata("embedding_dimension", String.valueOf(properties.getEmbeddingDimension()));
        upsertMetadata("embedding_model", properties.getEmbeddingModel());
        upsertMetadata("query_prefix", properties.getQueryPrefix());
        upsertMetadata("passage_prefix", properties.getPassagePrefix());
    }

    private String getMetadataValue(String key) {
        List<String> values = jdbcTemplate.query(
                "SELECT meta_value FROM literature_index_metadata WHERE meta_key = ?",
                (rs, rowNum) -> rs.getString("meta_value"),
                key
        );
        return values.isEmpty() ? null : values.get(0);
    }

    private void upsertMetadata(String key, String value) {
        jdbcTemplate.update(
                """
                        INSERT INTO literature_index_metadata (meta_key, meta_value)
                        VALUES (?, ?)
                        ON CONFLICT (meta_key)
                        DO UPDATE SET meta_value = EXCLUDED.meta_value
                        """,
                key,
                value
        );
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace('\u0000', ' ')
                .replaceAll("\\s+", " ")
                .trim();
    }

    private String sha256(byte[] content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(content);
            StringBuilder builder = new StringBuilder();
            for (byte current : hashed) {
                builder.append(String.format("%02x", current));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algoritam nije dostupan.", ex);
        }
    }

    private record ProcessedDocument(
            String fileName,
            String sourcePath,
            String title,
            Integer publicationYear,
            String checksum,
            String text
    ) {
    }

    private record ExistingDocument(long id, String checksum) {
    }
}
