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
import rs.ac.uns.ftn.springsecurityexample.dto.CancelExaminationRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.CompleteExaminationRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.CreateExaminationRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.CreateExaminationReportRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.ExaminationResponse;
import rs.ac.uns.ftn.springsecurityexample.dto.PatientResponse;
import rs.ac.uns.ftn.springsecurityexample.service.ExaminationManagementService;

import java.util.List;

@RestController
@RequestMapping(value = "/api/examinations", produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin
@Tag(name = "Pregledi", description = "Zakazivanje i pregled zakazanih pregleda")
@SecurityRequirement(name = "bearerAuth")
public class ExaminationManagementController {

    @Autowired
    private ExaminationManagementService examinationManagementService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Zakazivanje pregleda")
    public ResponseEntity<ExaminationResponse> schedule(@Valid @RequestBody CreateExaminationRequest request) {
        return new ResponseEntity<>(examinationManagementService.schedule(request), HttpStatus.CREATED);
    }

    @PatchMapping("/{examinationId}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Otkazivanje pregleda")
    public ResponseEntity<ExaminationResponse> cancel(
            @PathVariable Long examinationId,
            @Valid @RequestBody(required = false) CancelExaminationRequest request) {
        return ResponseEntity.ok(examinationManagementService.cancel(examinationId, request));
    }

    @PatchMapping("/{examinationId}/complete")
    @PreAuthorize("hasAuthority('ROLE_DOCTOR')")
    @Operation(summary = "Zavrsavanje pregleda")
    public ResponseEntity<ExaminationResponse> complete(
            @PathVariable Long examinationId,
            @Valid @RequestBody(required = false) CompleteExaminationRequest request) {
        return ResponseEntity.ok(examinationManagementService.complete(examinationId, request));
    }

    @PostMapping("/{examinationId}/report")
    @PreAuthorize("hasAuthority('ROLE_DOCTOR')")
    @Operation(summary = "Dodavanje izvestaja nakon zavrsenog pregleda")
    public ResponseEntity<PatientResponse> addReport(
            @PathVariable Long examinationId,
            @Valid @RequestBody CreateExaminationReportRequest request) {
        return ResponseEntity.ok(examinationManagementService.addReport(examinationId, request));
    }

    @GetMapping("/{examinationId}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_MEDICAL_NURSE', 'ROLE_DOCTOR')")
    @Operation(summary = "Pregled po ID-u")
    public ResponseEntity<ExaminationResponse> findById(@PathVariable Long examinationId) {
        return ResponseEntity.ok(examinationManagementService.findById(examinationId));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lista svih pregleda")
    public ResponseEntity<List<ExaminationResponse>> findAll() {
        return ResponseEntity.ok(examinationManagementService.findAll());
    }
}
