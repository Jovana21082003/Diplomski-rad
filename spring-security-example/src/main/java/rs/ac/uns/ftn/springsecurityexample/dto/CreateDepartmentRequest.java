package rs.ac.uns.ftn.springsecurityexample.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateDepartmentRequest {

    @NotBlank(message = "Naziv odeljenja je obavezan.")
    @Size(min = 2, max = 120, message = "Naziv odeljenja mora imati između 2 i 120 karaktera.")
    private String name;
    @Size(max = 160, message = "Lokacija može imati najviše 160 karaktera.")
    private String location;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}
