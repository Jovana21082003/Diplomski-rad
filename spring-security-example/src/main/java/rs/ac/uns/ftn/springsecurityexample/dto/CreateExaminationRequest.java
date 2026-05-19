package rs.ac.uns.ftn.springsecurityexample.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import rs.ac.uns.ftn.springsecurityexample.model.AsaClassification;
import rs.ac.uns.ftn.springsecurityexample.model.ExaminationKind;

import java.time.LocalDateTime;

public class CreateExaminationRequest {

    @NotNull(message = "Zakazivanje mora imati identifikator radnika koji kreira termin.")
    @Positive(message = "Identifikator radnika koji zakazuje mora biti pozitivan broj.")
    private Long scheduledById;
    @NotNull(message = "Pacijent je obavezan.")
    @Positive(message = "Pacijent mora imati ispravan identifikator.")
    private Long patientId;
    @NotNull(message = "Lekar je obavezan.")
    @Positive(message = "Lekar mora imati ispravan identifikator.")
    private Long doctorId;
    @Positive(message = "Medicinski tehničar mora imati ispravan identifikator.")
    private Long nurseId;
    @NotNull(message = "Vrsta pregleda je obavezna.")
    private ExaminationKind examinationKind;
    @Positive(message = "Vrsta pregleda mora imati ispravan identifikator.")
    private Long examinationTypeId;
    @Positive(message = "Trajanje pregleda mora biti pozitivan broj minuta.")
    private Integer durationMinutes;
    @Positive(message = "Operacija mora imati ispravan identifikator.")
    private Long operationId;
    @Size(max = 500, message = "Poruka za operaciju može imati najviše 500 karaktera.")
    private String operationMessage;
    private AsaClassification asaClassification;
    @NotNull(message = "Ordinacija je obavezna.")
    @Positive(message = "Ordinacija mora imati ispravan identifikator.")
    private Long roomId;
    @NotNull(message = "Termin pregleda je obavezan.")
    @Future(message = "Termin pregleda mora biti u budućnosti.")
    private LocalDateTime scheduledAt;

    @AssertTrue(message = "Opšti pregled mora imati odabranu vrstu pregleda.")
    public boolean isGeneralExaminationValid() {
        if (examinationKind != ExaminationKind.GENERAL) {
            return true;
        }

        return examinationTypeId != null;
    }

    @AssertTrue(message = "Preoperativni pregled mora imati trajanje, ASA klasifikaciju i poruku za operaciju.")
    public boolean isPreoperativeExaminationValid() {
        if (examinationKind != ExaminationKind.PREOPERATIVE) {
            return true;
        }

        return durationMinutes != null
                && operationId != null
                && asaClassification != null
                && operationMessage != null
                && !operationMessage.isBlank();
    }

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

    public Long getOperationId() {
        return operationId;
    }

    public void setOperationId(Long operationId) {
        this.operationId = operationId;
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
