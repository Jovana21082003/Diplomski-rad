package rs.ac.uns.ftn.springsecurityexample.dto;

import rs.ac.uns.ftn.springsecurityexample.model.AsaClassification;
import rs.ac.uns.ftn.springsecurityexample.model.ExaminationKind;
import rs.ac.uns.ftn.springsecurityexample.model.ExaminationStatus;

import java.time.LocalDateTime;

public class ExaminationResponse {

    private Long id;
    private LocalDateTime scheduledAt;
    private LocalDateTime plannedEndAt;
    private LocalDateTime cancelledAt;
    private LocalDateTime performedAt;
    private ExaminationKind examinationKind;
    private ExaminationStatus status;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorName;
    private Long nurseId;
    private String nurseName;
    private Long scheduledById;
    private String scheduledByName;
    private Long examinationTypeId;
    private String examinationTypeName;
    private Long operationId;
    private String operationMessage;
    private AsaClassification asaClassification;
    private Boolean approvedForOperation;
    private Long reportId;
    private LocalDateTime reportCreatedAt;
    private Long roomId;
    private String roomLabel;
    private Long departmentId;
    private String departmentName;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(LocalDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    public LocalDateTime getPerformedAt() {
        return performedAt;
    }

    public void setPerformedAt(LocalDateTime performedAt) {
        this.performedAt = performedAt;
    }

    public ExaminationKind getExaminationKind() {
        return examinationKind;
    }

    public void setExaminationKind(ExaminationKind examinationKind) {
        this.examinationKind = examinationKind;
    }

    public ExaminationStatus getStatus() {
        return status;
    }

    public void setStatus(ExaminationStatus status) {
        this.status = status;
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

    public Long getNurseId() {
        return nurseId;
    }

    public void setNurseId(Long nurseId) {
        this.nurseId = nurseId;
    }

    public String getNurseName() {
        return nurseName;
    }

    public void setNurseName(String nurseName) {
        this.nurseName = nurseName;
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

    public Long getExaminationTypeId() {
        return examinationTypeId;
    }

    public void setExaminationTypeId(Long examinationTypeId) {
        this.examinationTypeId = examinationTypeId;
    }

    public String getExaminationTypeName() {
        return examinationTypeName;
    }

    public void setExaminationTypeName(String examinationTypeName) {
        this.examinationTypeName = examinationTypeName;
    }

    public String getOperationMessage() {
        return operationMessage;
    }

    public Long getOperationId() {
        return operationId;
    }

    public void setOperationId(Long operationId) {
        this.operationId = operationId;
    }

    public void setOperationMessage(String operationMessage) {
        this.operationMessage = operationMessage;
    }

    public AsaClassification getAsaClassification() {
        return asaClassification;
    }

    public void setAsaClassification(AsaClassification asaClassification) {
        this.asaClassification = asaClassification;
    }

    public Boolean getApprovedForOperation() {
        return approvedForOperation;
    }

    public void setApprovedForOperation(Boolean approvedForOperation) {
        this.approvedForOperation = approvedForOperation;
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

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }
}
