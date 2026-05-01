package rs.ac.uns.ftn.springsecurityexample.dto;

import rs.ac.uns.ftn.springsecurityexample.model.EmployeeCategory;
import rs.ac.uns.ftn.springsecurityexample.model.MedicalStaffType;
import rs.ac.uns.ftn.springsecurityexample.model.NonMedicalStaffType;

import java.util.ArrayList;
import java.util.List;

public class CurrentUserResponse {

    private Long id;
    private String username;
    private List<RoleItem> roles = new ArrayList<>();
    private WorkerItem worker;
    private PatientItem patient;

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

    public List<RoleItem> getRoles() {
        return roles;
    }

    public void setRoles(List<RoleItem> roles) {
        this.roles = roles;
    }

    public WorkerItem getWorker() {
        return worker;
    }

    public void setWorker(WorkerItem worker) {
        this.worker = worker;
    }

    public PatientItem getPatient() {
        return patient;
    }

    public void setPatient(PatientItem patient) {
        this.patient = patient;
    }

    public static class RoleItem {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    public static class WorkerItem {
        private Long id;
        private String firstName;
        private String lastName;
        private String email;
        private EmployeeCategory employeeCategory;
        private MedicalStaffType medicalStaffType;
        private NonMedicalStaffType nonMedicalStaffType;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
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
    }

    public static class PatientItem {
        private Long id;
        private String firstName;
        private String lastName;
        private String email;
        private String phone;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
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
    }
}
