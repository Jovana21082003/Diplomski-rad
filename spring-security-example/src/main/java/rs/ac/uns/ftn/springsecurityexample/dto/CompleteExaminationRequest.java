package rs.ac.uns.ftn.springsecurityexample.dto;

import java.time.LocalDateTime;

public class CompleteExaminationRequest {

    private LocalDateTime performedAt;

    public LocalDateTime getPerformedAt() {
        return performedAt;
    }

    public void setPerformedAt(LocalDateTime performedAt) {
        this.performedAt = performedAt;
    }
}
