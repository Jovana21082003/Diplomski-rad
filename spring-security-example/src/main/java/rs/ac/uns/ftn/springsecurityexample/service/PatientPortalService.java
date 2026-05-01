package rs.ac.uns.ftn.springsecurityexample.service;

import rs.ac.uns.ftn.springsecurityexample.dto.ExaminationResponse;
import rs.ac.uns.ftn.springsecurityexample.dto.PatientResponse;

import java.util.List;

public interface PatientPortalService {
    PatientResponse getCurrentPatient(String username);
    List<ExaminationResponse> getCurrentPatientExaminations(String username);
}
