package rs.ac.uns.ftn.springsecurityexample.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "DOCTORS")
public class Doctor extends MedicalStaff {

    @Column(name = "specialization")
    private String specialization;

    @Column(name = "subspecialization")
    private String subspecialization;

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getSubspecialization() {
        return subspecialization;
    }

    public void setSubspecialization(String subspecialization) {
        this.subspecialization = subspecialization;
    }
}
