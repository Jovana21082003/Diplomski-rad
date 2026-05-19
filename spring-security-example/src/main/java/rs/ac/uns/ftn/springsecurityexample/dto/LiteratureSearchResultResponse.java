package rs.ac.uns.ftn.springsecurityexample.dto;

public class LiteratureSearchResultResponse {

    private String title;
    private String fileName;
    private String sourcePath;
    private Integer publicationYear;
    private String excerpt;
    private double similarity;
    private double recencyBoost;
    private double rankingScore;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getSourcePath() {
        return sourcePath;
    }

    public void setSourcePath(String sourcePath) {
        this.sourcePath = sourcePath;
    }

    public Integer getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(Integer publicationYear) {
        this.publicationYear = publicationYear;
    }

    public String getExcerpt() {
        return excerpt;
    }

    public void setExcerpt(String excerpt) {
        this.excerpt = excerpt;
    }

    public double getSimilarity() {
        return similarity;
    }

    public void setSimilarity(double similarity) {
        this.similarity = similarity;
    }

    public double getRecencyBoost() {
        return recencyBoost;
    }

    public void setRecencyBoost(double recencyBoost) {
        this.recencyBoost = recencyBoost;
    }

    public double getRankingScore() {
        return rankingScore;
    }

    public void setRankingScore(double rankingScore) {
        this.rankingScore = rankingScore;
    }
}
