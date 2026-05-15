package rs.ac.uns.ftn.springsecurityexample.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class CreateExaminationTypeRequest {

    @NotBlank(message = "Naziv vrste pregleda je obavezan.")
    @Size(min = 2, max = 120, message = "Naziv vrste pregleda mora imati između 2 i 120 karaktera.")
    private String name;
    @Size(max = 500, message = "Opis može imati najviše 500 karaktera.")
    private String description;
    @NotNull(message = "Trajanje je obavezno.")
    @Positive(message = "Trajanje mora biti pozitivan broj minuta.")
    private Integer durationMinutes;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

}
