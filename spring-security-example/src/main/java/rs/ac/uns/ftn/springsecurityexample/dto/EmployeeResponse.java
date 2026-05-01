package rs.ac.uns.ftn.springsecurityexample.dto;

import rs.ac.uns.ftn.springsecurityexample.model.EmployeeCategory;
import rs.ac.uns.ftn.springsecurityexample.model.MedicalStaffType;
import rs.ac.uns.ftn.springsecurityexample.model.NonMedicalStaffType;

public class EmployeeResponse {

    private Long id;
    private String username;
    private String firstName;
    private String lastName;
    private String email;
    private EmployeeCategory employeeCategory;
    private MedicalStaffType medicalStaffType;
    private NonMedicalStaffType nonMedicalStaffType;
    private String professionalTitle;
    private String educationLevel;
    private String specialization;
    private String subspecialization;
    private String profile;
    private Long supervisorId;
    private String supervisorName;
    private Long departmentId;
    private String departmentName;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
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

    public Long getSupervisorId() {
        return supervisorId;
    }

    public void setSupervisorId(Long supervisorId) {
        this.supervisorId = supervisorId;
    }

    public String getSupervisorName() {
        return supervisorName;
    }

    public void setSupervisorName(String supervisorName) {
        this.supervisorName = supervisorName;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }
}
