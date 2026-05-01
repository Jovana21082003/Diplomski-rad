package rs.ac.uns.ftn.springsecurityexample.dto;

import rs.ac.uns.ftn.springsecurityexample.model.EmployeeCategory;
import rs.ac.uns.ftn.springsecurityexample.model.MedicalStaffType;
import rs.ac.uns.ftn.springsecurityexample.model.NonMedicalStaffType;

public class CreateEmployeeRequest {

    private String username;
    private String password;
    private String firstName;
    private String lastName;
    private String email;
    private String professionalTitle;
    private String educationLevel;
    private EmployeeCategory employeeCategory;
    private MedicalStaffType medicalStaffType;
    private NonMedicalStaffType nonMedicalStaffType;
    private Long supervisorId;
    private Long departmentId;
    private String specialization;
    private String subspecialization;
    private String profile;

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
}
