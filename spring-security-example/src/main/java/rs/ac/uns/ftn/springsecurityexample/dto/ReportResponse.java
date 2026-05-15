package rs.ac.uns.ftn.springsecurityexample.dto;

import java.time.LocalDateTime;

public class ReportResponse {

    private Long id;
    private String findingText;
    private LocalDateTime createdAt;
    private Long doctorId;
    private String doctorName;
    private Boolean approvedForOperation;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFindingText() {
        return findingText;
    }

    public void setFindingText(String findingText) {
        this.findingText = findingText;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public Boolean getApprovedForOperation() {
        return approvedForOperation;
    }

    public void setApprovedForOperation(Boolean approvedForOperation) {
        this.approvedForOperation = approvedForOperation;
    }
}
