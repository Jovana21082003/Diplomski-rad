package rs.ac.uns.ftn.springsecurityexample.dto;

import java.time.LocalDateTime;

public class CancelOperationRequest {

    private LocalDateTime cancelledAt;

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(LocalDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
    }
}
