package rs.ac.uns.ftn.springsecurityexample.dto;

import rs.ac.uns.ftn.springsecurityexample.model.Gender;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PatientResponse {

    private Long id;
    private String jmbg;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private Gender gender;
    private Long medicalRecordId;
    private LocalDateTime medicalRecordCreatedAt;
    private List<ReportResponse> reports = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public Long getMedicalRecordId() {
        return medicalRecordId;
    }

    public void setMedicalRecordId(Long medicalRecordId) {
        this.medicalRecordId = medicalRecordId;
    }

    public LocalDateTime getMedicalRecordCreatedAt() {
        return medicalRecordCreatedAt;
    }

    public void setMedicalRecordCreatedAt(LocalDateTime medicalRecordCreatedAt) {
        this.medicalRecordCreatedAt = medicalRecordCreatedAt;
    }

    public List<ReportResponse> getReports() {
        return reports;
    }

    public void setReports(List<ReportResponse> reports) {
        this.reports = reports;
    }
}
