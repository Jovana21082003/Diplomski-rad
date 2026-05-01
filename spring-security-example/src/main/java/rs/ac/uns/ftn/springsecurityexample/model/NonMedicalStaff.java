package rs.ac.uns.ftn.springsecurityexample.model;

import jakarta.persistence.*;

@Entity
@Table(name = "NON_MEDICAL_STAFF")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class NonMedicalStaff extends Worker {

    @Enumerated(EnumType.STRING)
    @Column(name = "non_medical_staff_type", nullable = false)
    private NonMedicalStaffType nonMedicalStaffType;

    public NonMedicalStaffType getNonMedicalStaffType() {
        return nonMedicalStaffType;
    }

    public void setNonMedicalStaffType(NonMedicalStaffType nonMedicalStaffType) {
        this.nonMedicalStaffType = nonMedicalStaffType;
    }
}
