package rs.ac.uns.ftn.springsecurityexample.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.springsecurityexample.dto.CreateSalaryRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.SalaryResponse;
import rs.ac.uns.ftn.springsecurityexample.service.SalaryManagementService;

import java.util.List;

@RestController
@RequestMapping(value = "/api/salaries", produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin
@Tag(name = "Plate", description = "Obracun i pregled plata zaposlenih")
@SecurityRequirement(name = "bearerAuth")
public class SalaryManagementController {

    @Autowired
    private SalaryManagementService salaryManagementService;

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ACCOUNTANT')")
    @Operation(summary = "Kreiranje plate za radnika")
    public ResponseEntity<SalaryResponse> create(@RequestBody CreateSalaryRequest request) {
        return new ResponseEntity<>(salaryManagementService.create(request), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ACCOUNTANT', 'ROLE_ADMIN')")
    @Operation(summary = "Lista plata uz opcioni filter po radniku")
    public ResponseEntity<List<SalaryResponse>> findAll(@RequestParam(required = false) Long workerId) {
        return ResponseEntity.ok(salaryManagementService.findAll(workerId));
    }
}
