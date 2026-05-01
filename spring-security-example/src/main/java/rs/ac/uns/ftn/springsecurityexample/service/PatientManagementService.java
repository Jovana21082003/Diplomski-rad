package rs.ac.uns.ftn.springsecurityexample.service;

import rs.ac.uns.ftn.springsecurityexample.dto.CreatePatientRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.CreateReportRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.PatientResponse;

import java.util.List;

public interface PatientManagementService {
    PatientResponse createPatient(CreatePatientRequest request);
    PatientResponse findById(Long id);
    PatientResponse findByJmbg(String jmbg);
    List<PatientResponse> findAll();
    PatientResponse addReport(Long patientId, CreateReportRequest request);
}
