package rs.ac.uns.ftn.springsecurityexample.service;

import rs.ac.uns.ftn.springsecurityexample.dto.CancelExaminationRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.CompleteExaminationRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.CreateExaminationRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.CreateExaminationReportRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.ExaminationResponse;
import rs.ac.uns.ftn.springsecurityexample.dto.PatientResponse;

import java.util.List;

public interface ExaminationManagementService {
    ExaminationResponse schedule(CreateExaminationRequest request);
    ExaminationResponse cancel(Long examinationId, CancelExaminationRequest request);
    ExaminationResponse complete(Long examinationId, CompleteExaminationRequest request);
    PatientResponse addReport(Long examinationId, CreateExaminationReportRequest request);
    List<ExaminationResponse> findAll();
    ExaminationResponse findById(Long examinationId);
}
