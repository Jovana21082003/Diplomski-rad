package rs.ac.uns.ftn.springsecurityexample.dto;

import jakarta.validation.constraints.NotBlank;

public class LiteratureSearchRequest {

    @NotBlank(message = "Pitanje za semanticku pretragu je obavezno.")
    private String query;

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }
}
