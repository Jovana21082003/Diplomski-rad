package rs.ac.uns.ftn.springsecurityexample.dto;

import rs.ac.uns.ftn.springsecurityexample.model.AsaClassification;
import rs.ac.uns.ftn.springsecurityexample.model.ExaminationKind;

import java.time.LocalDateTime;

public class CreateExaminationRequest {

    private Long scheduledById;
    private Long patientId;
    private Long doctorId;
    private Long nurseId;
    private ExaminationKind examinationKind;
    private Long examinationTypeId;
    private Integer durationMinutes;
    private String operationMessage;
    private AsaClassification asaClassification;
    private Long roomId;
    private LocalDateTime scheduledAt;

    public Long getScheduledById() {
        return scheduledById;
    }

    public void setScheduledById(Long scheduledById) {
        this.scheduledById = scheduledById;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Long getNurseId() {
        return nurseId;
    }

    public void setNurseId(Long nurseId) {
        this.nurseId = nurseId;
    }

    public ExaminationKind getExaminationKind() {
        return examinationKind;
    }

    public void setExaminationKind(ExaminationKind examinationKind) {
        this.examinationKind = examinationKind;
    }

    public Long getExaminationTypeId() {
        return examinationTypeId;
    }

    public void setExaminationTypeId(Long examinationTypeId) {
        this.examinationTypeId = examinationTypeId;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getOperationMessage() {
        return operationMessage;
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

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }
}
