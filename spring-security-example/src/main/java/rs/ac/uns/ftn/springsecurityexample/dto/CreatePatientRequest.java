package rs.ac.uns.ftn.springsecurityexample.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import rs.ac.uns.ftn.springsecurityexample.model.Gender;

public class CreatePatientRequest {

    @NotBlank(message = "JMBG je obavezan.")
    @Pattern(regexp = "\\d{13}", message = "JMBG mora imati tačno 13 cifara.")
    private String jmbg;
    @NotBlank(message = "Ime je obavezno.")
    @Size(min = 2, max = 80, message = "Ime mora imati između 2 i 80 karaktera.")
    private String firstName;
    @NotBlank(message = "Prezime je obavezno.")
    @Size(min = 2, max = 80, message = "Prezime mora imati između 2 i 80 karaktera.")
    private String lastName;
    @Email(message = "Email adresa nije ispravna.")
    @Size(max = 120, message = "Email može imati najviše 120 karaktera.")
    private String email;
    @Pattern(regexp = "^$|\\+?[0-9][0-9\\-/ ]{5,19}$", message = "Telefon nije u ispravnom formatu.")
    private String phone;
    @NotNull(message = "Pol je obavezan.")
    private Gender gender;

    public String getJmbg() {
        return jmbg;
    }

    public void setJmbg(String jmbg) {
        this.jmbg = jmbg;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }
}
