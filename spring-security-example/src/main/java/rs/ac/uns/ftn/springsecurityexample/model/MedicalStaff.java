package rs.ac.uns.ftn.springsecurityexample.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

@Entity
@Table(name = "MEDICAL_STAFF")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class MedicalStaff extends Worker {

    @Column(name = "professional_title")
    private String professionalTitle;

    @Column(name = "education_level")
    private String educationLevel;

    @Enumerated(EnumType.STRING)
    @Column(name = "medical_staff_type", nullable = false)
    private MedicalStaffType medicalStaffType;

    @JsonIgnoreProperties({"employees", "rooms"})
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    public String getProfessionalTitle() {
        return professionalTitle;
    }

    public void setProfessionalTitle(String professionalTitle) {
        this.professionalTitle = professionalTitle;
    }

    public String getEducationLevel() {
        return educationLevel;
    }

    public void setEducationLevel(String educationLevel) {
        this.educationLevel = educationLevel;
    }

    public MedicalStaffType getMedicalStaffType() {
        return medicalStaffType;
    }

    public void setMedicalStaffType(MedicalStaffType medicalStaffType) {
        this.medicalStaffType = medicalStaffType;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }
}
