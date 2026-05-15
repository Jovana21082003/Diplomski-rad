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
import rs.ac.uns.ftn.springsecurityexample.dto.CreateExaminationTypeRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.ExaminationTypeResponse;
import rs.ac.uns.ftn.springsecurityexample.service.ExaminationTypeManagementService;

import java.util.List;

@RestController
@RequestMapping(value = "/api/examination-types", produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin
@Tag(name = "Vrste pregleda", description = "Sifarnik vrsta pregleda")
@SecurityRequirement(name = "bearerAuth")
public class ExaminationTypeManagementController {

    @Autowired
    private ExaminationTypeManagementService examinationTypeManagementService;

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMINISTRATIVE_WORKER')")
    @Operation(summary = "Dodavanje vrste pregleda")
    public ResponseEntity<ExaminationTypeResponse> create(@Valid @RequestBody CreateExaminationTypeRequest request) {
        return new ResponseEntity<>(examinationTypeManagementService.create(request), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lista vrsta pregleda")
    public ResponseEntity<List<ExaminationTypeResponse>> findAll() {
        return ResponseEntity.ok(examinationTypeManagementService.findAll());
    }
}
