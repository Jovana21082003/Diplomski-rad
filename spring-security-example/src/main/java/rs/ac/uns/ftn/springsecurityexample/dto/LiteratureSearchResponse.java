package rs.ac.uns.ftn.springsecurityexample.dto;

import java.util.List;

public class LiteratureSearchResponse {

    private String query;
    private List<LiteratureSearchResultResponse> results;

    public LiteratureSearchResponse() {
    }

    public LiteratureSearchResponse(String query, List<LiteratureSearchResultResponse> results) {
        this.query = query;
        this.results = results;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public List<LiteratureSearchResultResponse> getResults() {
        return results;
    }

    public void setResults(List<LiteratureSearchResultResponse> results) {
        this.results = results;
    }
}
