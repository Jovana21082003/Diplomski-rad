package rs.ac.uns.ftn.springsecurityexample.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "MEDICAL_TECHNICIANS")
public class MedicalTechnician extends MedicalStaff {

    @Column(name = "profile")
    private String profile;

    public String getProfile() {
        return profile;
    }

    public void setProfile(String profile) {
        this.profile = profile;
    }
}
