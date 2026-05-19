package rs.ac.uns.ftn.springsecurityexample.dto;

import java.time.LocalDateTime;

public class CompleteExaminationRequest {

    private LocalDateTime performedAt;
    private Long doctorId;
    private String findingText;
    private Boolean approvedForOperation;

    public LocalDateTime getPerformedAt() {
        return performedAt;
    }

    public void setPerformedAt(LocalDateTime performedAt) {
        this.performedAt = performedAt;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getFindingText() {
        return findingText;
    }

    public void setFindingText(String findingText) {
        this.findingText = findingText;
    }

    public Boolean getApprovedForOperation() {
        return approvedForOperation;
    }

    public void setApprovedForOperation(Boolean approvedForOperation) {
        this.approvedForOperation = approvedForOperation;
    }
}
