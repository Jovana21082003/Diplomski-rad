package rs.ac.uns.ftn.springsecurityexample.dto;

import java.util.List;

public class LiteratureSearchResponse {

    private String query;
    private String summary;
    private String summaryModel;
    private boolean summaryGenerated;
    private List<LiteratureSearchResultResponse> results;

    public LiteratureSearchResponse() {
    }

    public LiteratureSearchResponse(
            String query,
            String summary,
            String summaryModel,
            boolean summaryGenerated,
            List<LiteratureSearchResultResponse> results
    ) {
        this.query = query;
        this.summary = summary;
        this.summaryModel = summaryModel;
        this.summaryGenerated = summaryGenerated;
        this.results = results;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getSummaryModel() {
        return summaryModel;
    }

    public void setSummaryModel(String summaryModel) {
        this.summaryModel = summaryModel;
    }

    public boolean isSummaryGenerated() {
        return summaryGenerated;
    }

    public void setSummaryGenerated(boolean summaryGenerated) {
        this.summaryGenerated = summaryGenerated;
    }

    public List<LiteratureSearchResultResponse> getResults() {
        return results;
    }

    public void setResults(List<LiteratureSearchResultResponse> results) {
        this.results = results;
    }
}
