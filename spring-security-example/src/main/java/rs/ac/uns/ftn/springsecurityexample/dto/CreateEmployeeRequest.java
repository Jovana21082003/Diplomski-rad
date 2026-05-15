package rs.ac.uns.ftn.springsecurityexample.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import rs.ac.uns.ftn.springsecurityexample.model.EmployeeCategory;
import rs.ac.uns.ftn.springsecurityexample.model.MedicalStaffType;
import rs.ac.uns.ftn.springsecurityexample.model.NonMedicalStaffType;

public class CreateEmployeeRequest {

    @NotBlank(message = "Korisničko ime je obavezno.")
    @Size(min = 3, max = 64, message = "Korisničko ime mora imati između 3 i 64 karaktera.")
    private String username;
    @NotBlank(message = "Lozinka je obavezna.")
    @Size(min = 3, max = 128, message = "Lozinka mora imati između 3 i 128 karaktera.")
    private String password;
    @NotBlank(message = "Ime je obavezno.")
    @Size(min = 2, max = 80, message = "Ime mora imati između 2 i 80 karaktera.")
    private String firstName;
    @NotBlank(message = "Prezime je obavezno.")
    @Size(min = 2, max = 80, message = "Prezime mora imati između 2 i 80 karaktera.")
    private String lastName;
    @Email(message = "Email adresa nije ispravna.")
    @Size(max = 120, message = "Email može imati najviše 120 karaktera.")
    private String email;
    @Size(max = 120, message = "Stručno zvanje može imati najviše 120 karaktera.")
    private String professionalTitle;
    @Size(max = 120, message = "Nivo obrazovanja može imati najviše 120 karaktera.")
    private String educationLevel;
    @NotNull(message = "Kategorija zaposlenog je obavezna.")
    private EmployeeCategory employeeCategory;
    private MedicalStaffType medicalStaffType;
    private NonMedicalStaffType nonMedicalStaffType;
    @Positive(message = "Nadređeni mora imati ispravan identifikator.")
    private Long supervisorId;
    @Positive(message = "Odeljenje mora imati ispravan identifikator.")
    private Long departmentId;
    @Size(max = 120, message = "Specijalizacija može imati najviše 120 karaktera.")
    private String specialization;
    @Size(max = 120, message = "Subspecijalizacija može imati najviše 120 karaktera.")
    private String subspecialization;
    @Size(max = 120, message = "Profil može imati najviše 120 karaktera.")
    private String profile;

    @AssertTrue(message = "Medicinski zaposleni moraju imati tip medicinskog osoblja, stručno zvanje, nivo obrazovanja i odeljenje.")
    public boolean isMedicalDetailsValid() {
        if (employeeCategory != EmployeeCategory.MEDICAL) {
            return true;
        }

        return medicalStaffType != null
                && hasText(professionalTitle)
                && hasText(educationLevel)
                && departmentId != null;
    }

    @AssertTrue(message = "Nemedicinski zaposleni moraju imati tip nemedicinskog osoblja.")
    public boolean isNonMedicalDetailsValid() {
        if (employeeCategory != EmployeeCategory.NON_MEDICAL) {
            return true;
        }

        return nonMedicalStaffType != null;
    }

    @AssertTrue(message = "Lekar mora imati specijalizaciju.")
    public boolean isDoctorDetailsValid() {
        if (employeeCategory != EmployeeCategory.MEDICAL || medicalStaffType != MedicalStaffType.DOCTOR) {
            return true;
        }

        return hasText(specialization);
    }

    @AssertTrue(message = "Medicinski tehničar mora imati profil.")
    public boolean isTechnicianDetailsValid() {
        if (employeeCategory != EmployeeCategory.MEDICAL || medicalStaffType != MedicalStaffType.MEDICAL_TECHNICIAN) {
            return true;
        }

        return hasText(profile);
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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

    public EmployeeCategory getEmployeeCategory() {
        return employeeCategory;
    }

    public void setEmployeeCategory(EmployeeCategory employeeCategory) {
        this.employeeCategory = employeeCategory;
    }

    public MedicalStaffType getMedicalStaffType() {
        return medicalStaffType;
    }

    public void setMedicalStaffType(MedicalStaffType medicalStaffType) {
        this.medicalStaffType = medicalStaffType;
    }

    public NonMedicalStaffType getNonMedicalStaffType() {
        return nonMedicalStaffType;
    }

    public void setNonMedicalStaffType(NonMedicalStaffType nonMedicalStaffType) {
        this.nonMedicalStaffType = nonMedicalStaffType;
    }

    public Long getSupervisorId() {
        return supervisorId;
    }

    public void setSupervisorId(Long supervisorId) {
        this.supervisorId = supervisorId;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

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

    public String getProfile() {
        return profile;
    }

    public void setProfile(String profile) {
        this.profile = profile;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
