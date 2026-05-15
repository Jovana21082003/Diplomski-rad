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
import rs.ac.uns.ftn.springsecurityexample.dto.CreateDepartmentRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.DepartmentResponse;
import rs.ac.uns.ftn.springsecurityexample.service.DepartmentManagementService;

import java.util.List;

@RestController
@RequestMapping(value = "/api/departments", produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin
@Tag(name = "Odeljenja", description = "Upravljanje odeljenjima")
@SecurityRequirement(name = "bearerAuth")
public class DepartmentManagementController {

    @Autowired
    private DepartmentManagementService departmentManagementService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Dodavanje odeljenja")
    public ResponseEntity<DepartmentResponse> create(@Valid @RequestBody CreateDepartmentRequest request) {
        return new ResponseEntity<>(departmentManagementService.create(request), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lista odeljenja")
    public ResponseEntity<List<DepartmentResponse>> findAll() {
        return ResponseEntity.ok(departmentManagementService.findAll());
    }
}
