package rs.ac.uns.ftn.springsecurityexample.service;

import rs.ac.uns.ftn.springsecurityexample.dto.CreateSalaryRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.SalaryResponse;

import java.util.List;

public interface SalaryManagementService {
    SalaryResponse create(CreateSalaryRequest request);
    List<SalaryResponse> findAll(Long workerId);
}
