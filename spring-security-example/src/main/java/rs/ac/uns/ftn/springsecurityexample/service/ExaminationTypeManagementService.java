package rs.ac.uns.ftn.springsecurityexample.service;

import rs.ac.uns.ftn.springsecurityexample.dto.CreateExaminationTypeRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.ExaminationTypeResponse;

import java.util.List;

public interface ExaminationTypeManagementService {
    ExaminationTypeResponse create(CreateExaminationTypeRequest request);
    List<ExaminationTypeResponse> findAll();
}
