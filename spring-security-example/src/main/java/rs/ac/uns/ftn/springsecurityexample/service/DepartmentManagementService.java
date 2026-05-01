package rs.ac.uns.ftn.springsecurityexample.service;

import rs.ac.uns.ftn.springsecurityexample.dto.CreateDepartmentRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.DepartmentResponse;

import java.util.List;

public interface DepartmentManagementService {
    DepartmentResponse create(CreateDepartmentRequest request);
    List<DepartmentResponse> findAll();
}
