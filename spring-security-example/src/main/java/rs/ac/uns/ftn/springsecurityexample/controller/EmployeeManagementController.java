package rs.ac.uns.ftn.springsecurityexample.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.springsecurityexample.dto.CreateEmployeeRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.EmployeeResponse;
import rs.ac.uns.ftn.springsecurityexample.model.EmployeeCategory;
import rs.ac.uns.ftn.springsecurityexample.model.MedicalStaffType;
import rs.ac.uns.ftn.springsecurityexample.model.NonMedicalStaffType;
import rs.ac.uns.ftn.springsecurityexample.service.EmployeeManagementService;

import java.util.List;

@RestController
@RequestMapping(value = "/api/employees", produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin
@Tag(name = "Zaposleni", description = "Upravljanje radnicima klinike")
@SecurityRequirement(name = "bearerAuth")
public class EmployeeManagementController {

    @Autowired
    private EmployeeManagementService employeeManagementService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Kreiranje radnika")
    public ResponseEntity<EmployeeResponse> create(@Valid @RequestBody CreateEmployeeRequest request) {
        return new ResponseEntity<>(employeeManagementService.createEmployee(request), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Pregled radnika uz opcione filtere po kategoriji i konkretnom tipu")
    public ResponseEntity<List<EmployeeResponse>> findAll(
            @RequestParam(required = false) EmployeeCategory employeeCategory,
            @RequestParam(required = false) MedicalStaffType medicalStaffType,
            @RequestParam(required = false) NonMedicalStaffType nonMedicalStaffType) {
        return ResponseEntity.ok(employeeManagementService.findEmployees(employeeCategory, medicalStaffType, nonMedicalStaffType));
    }
}
