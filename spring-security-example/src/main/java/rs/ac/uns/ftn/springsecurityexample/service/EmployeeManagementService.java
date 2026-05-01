package rs.ac.uns.ftn.springsecurityexample.service;

import rs.ac.uns.ftn.springsecurityexample.dto.CreateEmployeeRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.EmployeeResponse;
import rs.ac.uns.ftn.springsecurityexample.model.EmployeeCategory;
import rs.ac.uns.ftn.springsecurityexample.model.MedicalStaffType;
import rs.ac.uns.ftn.springsecurityexample.model.NonMedicalStaffType;

import java.util.List;

public interface EmployeeManagementService {
    EmployeeResponse createEmployee(CreateEmployeeRequest request);
    List<EmployeeResponse> findEmployees(EmployeeCategory employeeCategory, MedicalStaffType medicalStaffType, NonMedicalStaffType nonMedicalStaffType);
}
