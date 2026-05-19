package rs.ac.uns.ftn.springsecurityexample.service.semantic;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.springsecurityexample.config.SemanticSearchProperties;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class PythonEmbeddingClient {

    private final ObjectMapper objectMapper;
    private final SemanticSearchProperties properties;
    private final RestClient restClient;

    public PythonEmbeddingClient(ObjectMapper objectMapper, SemanticSearchProperties properties) {
        this.objectMapper = objectMapper;
        this.properties = properties;
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(10_000);
        requestFactory.setReadTimeout(300_000);
        this.restClient = RestClient.builder()
                .requestFactory(requestFactory)
                .build();
    }

    public boolean isConfigured() {
        return properties.getEmbeddingServiceUrl() != null && !properties.getEmbeddingServiceUrl().isBlank();
    }

    public List<Double> embed(String input) {
        return embedBatch(List.of(input)).get(0);
    }

    public List<List<Double>> embedBatch(List<String> inputs) {
        if (!isConfigured()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "URL lokalnog embedding servisa nije podešen.");
        }

        if (inputs == null || inputs.isEmpty()) {
            return List.of();
        }

        try {
            String responseBody = restClient.post()
                    .uri(properties.getEmbeddingServiceUrl())
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(inputs)
                    .retrieve()
                    .onStatus(status -> status.isError(), (request, response) -> {
                        String body = new String(response.getBody().readAllBytes());
                        throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                                "Lokalni embedding servis je vratio grešku: " + response.getStatusCode().value()
                                        + formatBodySnippet(body));
                    })
                    .body(String.class);

            if (responseBody == null || responseBody.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "Lokalni embedding servis je vratio prazan odgovor.");
            }

            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode embeddingsNode = root.path("embeddings");
            if (embeddingsNode.isMissingNode() || embeddingsNode.isNull()) {
                if (root.isArray()) {
                    embeddingsNode = root;
                } else {
                    throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                            "Lokalni embedding servis nije vratio embeddings niz.");
                }
            }

            if (!embeddingsNode.isArray()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "Lokalni embedding servis nije vratio embeddings niz.");
            }

            List<List<Double>> result = new ArrayList<>();
            extractEmbeddings(embeddingsNode, result);

            if (result.size() != inputs.size()) {
                if (inputs.size() > 1) {
                    return embedIndividually(inputs);
                }
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "Lokalni embedding servis je vratio neočekivan broj embedding-a. Odgovor: " + formatBodySnippet(responseBody));
            }

            return result;
        } catch (ResourceAccessException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Nije moguće uspostaviti vezu sa lokalnim embedding servisom na " + properties.getEmbeddingServiceUrl() + ".", ex);
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (RestClientException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Greška pri pozivu lokalnog embedding servisa.", ex);
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Neuspešna komunikacija sa lokalnim embedding servisom.", ex);
        }
    }

    private List<List<Double>> embedIndividually(List<String> inputs) {
        return inputs.stream()
                .map(this::embed)
                .collect(Collectors.toList());
    }

    private void extractEmbeddings(JsonNode node, List<List<Double>> collector) {
        if (node == null || node.isNull()) {
            return;
        }

        if (isEmbeddingVector(node)) {
            collector.add(parseVector(node));
            return;
        }

        if (node.isArray()) {
            for (JsonNode child : node) {
                extractEmbeddings(child, collector);
            }
            return;
        }

        if (node.isObject()) {
            Iterator<JsonNode> fields = node.elements();
            while (fields.hasNext()) {
                extractEmbeddings(fields.next(), collector);
            }
        }
    }

    private boolean isEmbeddingVector(JsonNode node) {
        if (!node.isArray() || node.size() != properties.getEmbeddingDimension()) {
            return false;
        }

        for (JsonNode item : node) {
            if (!item.isNumber()) {
                return false;
            }
        }
        return true;
    }

    private List<Double> parseVector(JsonNode node) {
        List<Double> vector = new ArrayList<>();
        for (JsonNode value : node) {
            vector.add(value.asDouble());
        }
        validateDimension(vector);
        return vector;
    }

    private void validateDimension(List<Double> vector) {
        if (vector.size() != properties.getEmbeddingDimension()) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Lokalni embedding servis je vratio vektor dimenzije " + vector.size()
                            + ", očekivano je " + properties.getEmbeddingDimension() + ".");
        }
    }

    private String formatBodySnippet(String body) {
        if (body == null || body.isBlank()) {
            return "";
        }
        String compact = body.replaceAll("\\s+", " ").trim();
        if (compact.length() > 220) {
            compact = compact.substring(0, 220) + "...";
        }
        return " - " + compact;
    }
}
