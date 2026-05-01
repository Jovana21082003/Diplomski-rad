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
import rs.ac.uns.ftn.springsecurityexample.dto.CreatePatientRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.CreateReportRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.PatientResponse;
import rs.ac.uns.ftn.springsecurityexample.service.PatientManagementService;

import java.util.List;

@RestController
@RequestMapping(value = "/api/patients", produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin
@Tag(name = "Pacijenti", description = "Upravljanje pacijentima, kartonima i izvestajima")
@SecurityRequirement(name = "bearerAuth")
public class PatientManagementController {

    @Autowired
    private PatientManagementService patientManagementService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Dodavanje novog pacijenta i automatsko kreiranje elektronskog kartona")
    public ResponseEntity<PatientResponse> create(@RequestBody CreatePatientRequest request) {
        return new ResponseEntity<>(patientManagementService.createPatient(request), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_DOCTOR')")
    @Operation(summary = "Lista svih pacijenata")
    public ResponseEntity<List<PatientResponse>> findAll() {
        return ResponseEntity.ok(patientManagementService.findAll());
    }

    @GetMapping("/{patientId}")
    @PreAuthorize("hasAuthority('ROLE_DOCTOR')")
    @Operation(summary = "Pacijent po ID-u")
    public ResponseEntity<PatientResponse> findById(@PathVariable Long patientId) {
        return ResponseEntity.ok(patientManagementService.findById(patientId));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAuthority('ROLE_DOCTOR')")
    @Operation(summary = "Pretraga pacijenta po JMBG-u")
    public ResponseEntity<PatientResponse> findByJmbg(@RequestParam String jmbg) {
        return ResponseEntity.ok(patientManagementService.findByJmbg(jmbg));
    }

    @PostMapping("/{patientId}/reports")
    @PreAuthorize("hasAuthority('ROLE_DOCTOR')")
    @Operation(summary = "Dodavanje izvestaja u pacijentov karton")
    public ResponseEntity<PatientResponse> addReport(@PathVariable Long patientId, @RequestBody CreateReportRequest request) {
        return ResponseEntity.ok(patientManagementService.addReport(patientId, request));
    }
}
