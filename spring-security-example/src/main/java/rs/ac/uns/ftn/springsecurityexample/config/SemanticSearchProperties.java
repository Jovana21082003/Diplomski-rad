package rs.ac.uns.ftn.springsecurityexample.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "semantic.search")
public class SemanticSearchProperties {

    private boolean enabled = true;
    private boolean autoIndexOnStartup = true;
    private String papersDirectory = "../Papers";
    private int chunkSize = 1400;
    private int chunkOverlap = 220;
    private int maxResults = 6;
    private double recencyBoost = 0.08;
    private int recencyWindowYears = 12;
    private int embeddingDimension = 768;
    private String embeddingModel = "intfloat/e5-base";
    private String embeddingServiceUrl = "http://127.0.0.1:8001/embed";
    private String queryPrefix = "query: ";
    private String passagePrefix = "passage: ";
    private boolean summaryEnabled = true;
    private String summaryModel = "llama3.2:3b";
    private String summaryServiceUrl = "http://127.0.0.1:11434/api/generate";
    private int summaryMaxChunks = 4;
    private double summaryTemperature = 0.2;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isAutoIndexOnStartup() {
        return autoIndexOnStartup;
    }

    public void setAutoIndexOnStartup(boolean autoIndexOnStartup) {
        this.autoIndexOnStartup = autoIndexOnStartup;
    }

    public String getPapersDirectory() {
        return papersDirectory;
    }

    public void setPapersDirectory(String papersDirectory) {
        this.papersDirectory = papersDirectory;
    }

    public int getChunkSize() {
        return chunkSize;
    }

    public void setChunkSize(int chunkSize) {
        this.chunkSize = chunkSize;
    }

    public int getChunkOverlap() {
        return chunkOverlap;
    }

    public void setChunkOverlap(int chunkOverlap) {
        this.chunkOverlap = chunkOverlap;
    }

    public int getMaxResults() {
        return maxResults;
    }

    public void setMaxResults(int maxResults) {
        this.maxResults = maxResults;
    }

    public double getRecencyBoost() {
        return recencyBoost;
    }

    public void setRecencyBoost(double recencyBoost) {
        this.recencyBoost = recencyBoost;
    }

    public int getRecencyWindowYears() {
        return recencyWindowYears;
    }

    public void setRecencyWindowYears(int recencyWindowYears) {
        this.recencyWindowYears = recencyWindowYears;
    }

    public int getEmbeddingDimension() {
        return embeddingDimension;
    }

    public void setEmbeddingDimension(int embeddingDimension) {
        this.embeddingDimension = embeddingDimension;
    }

    public String getEmbeddingModel() {
        return embeddingModel;
    }

    public void setEmbeddingModel(String embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    public String getEmbeddingServiceUrl() {
        return embeddingServiceUrl;
    }

    public void setEmbeddingServiceUrl(String embeddingServiceUrl) {
        this.embeddingServiceUrl = embeddingServiceUrl;
    }

    public String getQueryPrefix() {
        return queryPrefix;
    }

    public void setQueryPrefix(String queryPrefix) {
        this.queryPrefix = queryPrefix;
    }

    public String getPassagePrefix() {
        return passagePrefix;
    }

    public void setPassagePrefix(String passagePrefix) {
        this.passagePrefix = passagePrefix;
    }

    public boolean isSummaryEnabled() {
        return summaryEnabled;
    }

    public void setSummaryEnabled(boolean summaryEnabled) {
        this.summaryEnabled = summaryEnabled;
    }

    public String getSummaryModel() {
        return summaryModel;
    }

    public void setSummaryModel(String summaryModel) {
        this.summaryModel = summaryModel;
    }

    public String getSummaryServiceUrl() {
        return summaryServiceUrl;
    }

    public void setSummaryServiceUrl(String summaryServiceUrl) {
        this.summaryServiceUrl = summaryServiceUrl;
    }

    public int getSummaryMaxChunks() {
        return summaryMaxChunks;
    }

    public void setSummaryMaxChunks(int summaryMaxChunks) {
        this.summaryMaxChunks = summaryMaxChunks;
    }

    public double getSummaryTemperature() {
        return summaryTemperature;
    }

    public void setSummaryTemperature(double summaryTemperature) {
        this.summaryTemperature = summaryTemperature;
    }
}
