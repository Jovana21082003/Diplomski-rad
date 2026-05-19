package rs.ac.uns.ftn.springsecurityexample.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class CreateOperationRequest {

    @NotNull(message = "Administrativni radnik je obavezan.")
    @Positive(message = "Administrativni radnik mora imati ispravan identifikator.")
    private Long scheduledById;

    @NotNull(message = "Pacijent je obavezan.")
    @Positive(message = "Pacijent mora imati ispravan identifikator.")
    private Long patientId;

    @NotNull(message = "Sala je obavezna.")
    @Positive(message = "Sala mora imati ispravan identifikator.")
    private Long roomId;

    @NotNull(message = "Datum i vreme operacije su obavezni.")
    @Future(message = "Operacija mora biti planirana u budućnosti.")
    private LocalDateTime scheduledAt;

    @NotNull(message = "Trajanje operacije je obavezno.")
    @Positive(message = "Trajanje operacije mora biti pozitivan broj minuta.")
    private Integer durationMinutes;

    @NotNull(message = "Iznos avansa je obavezan.")
    @Positive(message = "Iznos avansa mora biti pozitivan.")
    private BigDecimal advanceAmount;

    @NotEmpty(message = "Potrebno je odabrati najmanje dva lekara.")
    private List<Long> doctorIds;

    @NotEmpty(message = "Potrebno je odabrati najmanje dve medicinske sestre/tehničara.")
    private List<Long> nurseIds;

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

    public List<Long> getDoctorIds() {
        return doctorIds;
    }

    public void setDoctorIds(List<Long> doctorIds) {
        this.doctorIds = doctorIds;
    }

    public List<Long> getNurseIds() {
        return nurseIds;
    }

    public void setNurseIds(List<Long> nurseIds) {
        this.nurseIds = nurseIds;
    }
}
