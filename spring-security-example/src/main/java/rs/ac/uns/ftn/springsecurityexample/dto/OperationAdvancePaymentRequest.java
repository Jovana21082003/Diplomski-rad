package rs.ac.uns.ftn.springsecurityexample.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class OperationAdvancePaymentRequest {

    @NotNull(message = "Potvrda statusa avansa je obavezna.")
    private Boolean paid;

    private LocalDateTime paidAt;

    public Boolean getPaid() {
        return paid;
    }

    public void setPaid(Boolean paid) {
        this.paid = paid;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }
}
