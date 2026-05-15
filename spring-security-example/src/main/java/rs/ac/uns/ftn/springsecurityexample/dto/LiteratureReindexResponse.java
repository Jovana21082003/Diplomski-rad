package rs.ac.uns.ftn.springsecurityexample.dto;

public class LiteratureReindexResponse {

    private int documentsIndexed;
    private int chunksIndexed;
    private int documentsSkipped;

    public LiteratureReindexResponse() {
    }

    public LiteratureReindexResponse(int documentsIndexed, int chunksIndexed, int documentsSkipped) {
        this.documentsIndexed = documentsIndexed;
        this.chunksIndexed = chunksIndexed;
        this.documentsSkipped = documentsSkipped;
    }

    public int getDocumentsIndexed() {
        return documentsIndexed;
    }

    public void setDocumentsIndexed(int documentsIndexed) {
        this.documentsIndexed = documentsIndexed;
    }

    public int getChunksIndexed() {
        return chunksIndexed;
    }

    public void setChunksIndexed(int chunksIndexed) {
        this.chunksIndexed = chunksIndexed;
    }

    public int getDocumentsSkipped() {
        return documentsSkipped;
    }

    public void setDocumentsSkipped(int documentsSkipped) {
        this.documentsSkipped = documentsSkipped;
    }
}
