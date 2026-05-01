package rs.ac.uns.ftn.springsecurityexample.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.springsecurityexample.dto.CreateDepartmentRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.DepartmentResponse;
import rs.ac.uns.ftn.springsecurityexample.model.Department;
import rs.ac.uns.ftn.springsecurityexample.repository.DepartmentRepository;
import rs.ac.uns.ftn.springsecurityexample.service.DepartmentManagementService;

import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@Transactional(readOnly = true)
public class DepartmentManagementServiceImpl implements DepartmentManagementService {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Override
    @Transactional
    public DepartmentResponse create(CreateDepartmentRequest request) {
        if (request.getName() == null || request.getName().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "Naziv odeljenja je obavezan.");
        }
        if (departmentRepository.existsByName(request.getName())) {
            throw new ResponseStatusException(BAD_REQUEST, "Odeljenje sa tim nazivom vec postoji.");
        }

        Department department = new Department();
        department.setName(request.getName());
        department.setLocation(request.getLocation());
        return mapToResponse(departmentRepository.save(department));
    }

    @Override
    public List<DepartmentResponse> findAll() {
        return departmentRepository.findAll().stream().map(this::mapToResponse).toList();
    }

    private DepartmentResponse mapToResponse(Department department) {
        DepartmentResponse response = new DepartmentResponse();
        response.setId(department.getId());
        response.setName(department.getName());
        response.setLocation(department.getLocation());
        return response;
    }
}
