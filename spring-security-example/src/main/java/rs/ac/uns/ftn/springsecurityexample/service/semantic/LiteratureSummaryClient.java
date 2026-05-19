package rs.ac.uns.ftn.springsecurityexample.service.semantic;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import rs.ac.uns.ftn.springsecurityexample.config.SemanticSearchProperties;
import rs.ac.uns.ftn.springsecurityexample.dto.LiteratureSearchResultResponse;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class LiteratureSummaryClient {

    private static final Logger LOGGER = LoggerFactory.getLogger(LiteratureSummaryClient.class);

    private final ObjectMapper objectMapper;
    private final SemanticSearchProperties properties;
    private final RestClient restClient;

    public LiteratureSummaryClient(ObjectMapper objectMapper, SemanticSearchProperties properties) {
        this.objectMapper = objectMapper;
        this.properties = properties;

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(10_000);
        requestFactory.setReadTimeout(180_000);

        this.restClient = RestClient.builder()
                .requestFactory(requestFactory)
                .build();
    }

    public boolean isConfigured() {
        return properties.isSummaryEnabled()
                && properties.getSummaryServiceUrl() != null
                && !properties.getSummaryServiceUrl().isBlank()
                && properties.getSummaryModel() != null
                && !properties.getSummaryModel().isBlank();
    }

    public SummaryResult summarize(String query, List<LiteratureSearchResultResponse> results) {
        if (!isConfigured() || results == null || results.isEmpty()) {
            return SummaryResult.empty();
        }

        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("model", properties.getSummaryModel());
            payload.put("stream", false);
            payload.put("prompt", buildPrompt(query, results));
            payload.put("options", Map.of("temperature", properties.getSummaryTemperature()));

            String responseBody = restClient.post()
                    .uri(properties.getSummaryServiceUrl())
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(String.class);

            if (responseBody == null || responseBody.isBlank()) {
                return SummaryResult.empty();
            }

            JsonNode root = objectMapper.readTree(responseBody);
            String text = extractSummaryText(root);
            if (text.isBlank()) {
                return SummaryResult.empty();
            }

            return new SummaryResult(cleanText(text), properties.getSummaryModel(), true);
        } catch (Exception ex) {
            LOGGER.warn("LLM sažetak literature nije dostupan: {}", ex.getMessage());
            return SummaryResult.empty();
        }
    }

    private String buildPrompt(String query, List<LiteratureSearchResultResponse> results) {
        int maxChunks = Math.max(1, properties.getSummaryMaxChunks());
        String context = results.stream()
                .limit(maxChunks)
                .map(this::formatResult)
                .collect(Collectors.joining("\n\n"));

        return """
                You are a medical literature assistant for an ENT doctor.
                Based only on the extracted parts of scientific papers, write a short, clinically useful summary in English.
                Use only the information from the provided context. Do not add assumptions, outside medical knowledge, recommendations, or conclusions that are not clearly supported by the extracted text.
                If the context does not contain enough information for a reliable answer, write exactly:
                "The available extracted literature passages do not contain enough information for a reliable summary."
                Do not list authors, keywords, DOI identifiers, references, or technical metadata unless they directly affect clinical interpretation.
                Focus only on:
                1. the most relevant clinical findings and recommendations from the source text,
                2. possible causes, diagnostic steps, or treatment options only if they are explicitly mentioned,
                3. important limitations or cautions only if they are stated in the text.
                The output must be 1 to 3 short paragraphs, in clear medical English, without headings such as "Clinical summary:" and without any closing remarks outside the summary.

                Doctor's question:
                %s

                Context from semantic search:
                %s
                """.formatted(query, context);
    }

    private String formatResult(LiteratureSearchResultResponse result) {
        String year = result.getPublicationYear() == null ? "godina nepoznata" : result.getPublicationYear().toString();
        return """
                Naslov: %s
                Godina: %s
                Sadržaj: %s
                """.formatted(
                defaultText(result.getTitle(), "Nepoznat rad"),
                year,
                defaultText(result.getExcerpt(), "")
        );
    }

    private String extractSummaryText(JsonNode root) {
        if (root == null || root.isNull()) {
            return "";
        }

        String response = root.path("response").asText("");
        if (!response.isBlank()) {
            return response;
        }

        JsonNode contentNode = root.path("message").path("content");
        if (contentNode.isTextual() && !contentNode.asText().isBlank()) {
            return contentNode.asText();
        }

        JsonNode choices = root.path("choices");
        if (choices.isArray() && !choices.isEmpty()) {
            JsonNode first = choices.get(0);
            String messageContent = first.path("message").path("content").asText("");
            if (!messageContent.isBlank()) {
                return messageContent;
            }
            String text = first.path("text").asText("");
            if (!text.isBlank()) {
                return text;
            }
        }

        return "";
    }

    private String cleanText(String value) {
        return value
                .replace('\u0000', ' ')
                .replaceAll("\\s+\\n", "\n")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }

    private String defaultText(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    public record SummaryResult(String summary, String model, boolean generated) {
        public static SummaryResult empty() {
            return new SummaryResult(null, null, false);
        }
    }
}
