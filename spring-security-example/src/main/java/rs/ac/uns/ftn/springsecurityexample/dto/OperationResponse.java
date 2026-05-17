package rs.ac.uns.ftn.springsecurityexample.dto;

import rs.ac.uns.ftn.springsecurityexample.model.OperationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OperationResponse {

    private Long id;
    private Long patientId;
    private String patientName;
    private Long scheduledById;
    private String scheduledByName;
    private Long roomId;
    private String roomLabel;
    private Long preoperativeExaminationId;
    private LocalDateTime preoperativeScheduledAt;
    private LocalDateTime preoperativeReportCreatedAt;
    private String preoperativeDoctorName;
    private Boolean preoperativeApproved;
    private String preoperativeOpinion;
    private Long reportId;
    private LocalDateTime reportCreatedAt;
    private String reportDoctorName;
    private String reportFindingText;
    private LocalDateTime scheduledAt;
    private LocalDateTime plannedEndAt;
    private Integer durationMinutes;
    private BigDecimal advanceAmount;
    private boolean advancePaid;
    private LocalDateTime advancePaidAt;
    private LocalDateTime cancelledAt;
    private OperationStatus status;
    private boolean readyForConfirmation;
    private List<Long> doctorIds = new ArrayList<>();
    private List<String> doctorNames = new ArrayList<>();
    private List<Long> nurseIds = new ArrayList<>();
    private List<String> nurseNames = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Long getScheduledById() {
        return scheduledById;
    }

    public void setScheduledById(Long scheduledById) {
        this.scheduledById = scheduledById;
    }

    public String getScheduledByName() {
        return scheduledByName;
    }

    public void setScheduledByName(String scheduledByName) {
        this.scheduledByName = scheduledByName;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public String getRoomLabel() {
        return roomLabel;
    }

    public void setRoomLabel(String roomLabel) {
        this.roomLabel = roomLabel;
    }

    public Long getPreoperativeExaminationId() {
        return preoperativeExaminationId;
    }

    public void setPreoperativeExaminationId(Long preoperativeExaminationId) {
        this.preoperativeExaminationId = preoperativeExaminationId;
    }

    public LocalDateTime getPreoperativeScheduledAt() {
        return preoperativeScheduledAt;
    }

    public void setPreoperativeScheduledAt(LocalDateTime preoperativeScheduledAt) {
        this.preoperativeScheduledAt = preoperativeScheduledAt;
    }

    public LocalDateTime getPreoperativeReportCreatedAt() {
        return preoperativeReportCreatedAt;
    }

    public void setPreoperativeReportCreatedAt(LocalDateTime preoperativeReportCreatedAt) {
        this.preoperativeReportCreatedAt = preoperativeReportCreatedAt;
    }

    public String getPreoperativeDoctorName() {
        return preoperativeDoctorName;
    }

    public void setPreoperativeDoctorName(String preoperativeDoctorName) {
        this.preoperativeDoctorName = preoperativeDoctorName;
    }

    public Boolean getPreoperativeApproved() {
        return preoperativeApproved;
    }

    public void setPreoperativeApproved(Boolean preoperativeApproved) {
        this.preoperativeApproved = preoperativeApproved;
    }

    public String getPreoperativeOpinion() {
        return preoperativeOpinion;
    }

    public void setPreoperativeOpinion(String preoperativeOpinion) {
        this.preoperativeOpinion = preoperativeOpinion;
    }

    public Long getReportId() {
        return reportId;
    }

    public void setReportId(Long reportId) {
        this.reportId = reportId;
    }

    public LocalDateTime getReportCreatedAt() {
        return reportCreatedAt;
    }

    public void setReportCreatedAt(LocalDateTime reportCreatedAt) {
        this.reportCreatedAt = reportCreatedAt;
    }

    public String getReportDoctorName() {
        return reportDoctorName;
    }

    public void setReportDoctorName(String reportDoctorName) {
        this.reportDoctorName = reportDoctorName;
    }

    public String getReportFindingText() {
        return reportFindingText;
    }

    public void setReportFindingText(String reportFindingText) {
        this.reportFindingText = reportFindingText;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }

    public LocalDateTime getPlannedEndAt() {
        return plannedEndAt;
    }

    public void setPlannedEndAt(LocalDateTime plannedEndAt) {
        this.plannedEndAt = plannedEndAt;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public BigDecimal getAdvanceAmount() {
        return advanceAmount;
    }

    public void setAdvanceAmount(BigDecimal advanceAmount) {
        this.advanceAmount = advanceAmount;
    }

    public boolean isAdvancePaid() {
        return advancePaid;
    }

    public void setAdvancePaid(boolean advancePaid) {
        this.advancePaid = advancePaid;
    }

    public LocalDateTime getAdvancePaidAt() {
        return advancePaidAt;
    }

    public void setAdvancePaidAt(LocalDateTime advancePaidAt) {
        this.advancePaidAt = advancePaidAt;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(LocalDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    public OperationStatus getStatus() {
        return status;
    }

    public void setStatus(OperationStatus status) {
        this.status = status;
    }

    public boolean isReadyForConfirmation() {
        return advancePaid && Boolean.TRUE.equals(preoperativeApproved);
    }

    public boolean getReadyForConfirmation() {
        return isReadyForConfirmation();
    }

    public void setReadyForConfirmation(boolean readyForConfirmation) {
        this.readyForConfirmation = readyForConfirmation;
    }

    public List<Long> getDoctorIds() {
        return doctorIds;
    }

    public void setDoctorIds(List<Long> doctorIds) {
        this.doctorIds = doctorIds;
    }

    public List<String> getDoctorNames() {
        return doctorNames;
    }

    public void setDoctorNames(List<String> doctorNames) {
        this.doctorNames = doctorNames;
    }

    public List<Long> getNurseIds() {
        return nurseIds;
    }

    public void setNurseIds(List<Long> nurseIds) {
        this.nurseIds = nurseIds;
    }

    public List<String> getNurseNames() {
        return nurseNames;
    }

    public void setNurseNames(List<String> nurseNames) {
        this.nurseNames = nurseNames;
    }
}
