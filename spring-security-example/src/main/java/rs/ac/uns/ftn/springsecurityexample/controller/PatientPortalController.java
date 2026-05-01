package rs.ac.uns.ftn.springsecurityexample.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.uns.ftn.springsecurityexample.dto.ExaminationResponse;
import rs.ac.uns.ftn.springsecurityexample.dto.PatientResponse;
import rs.ac.uns.ftn.springsecurityexample.service.PatientPortalService;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping(value = "/api/patient-portal", produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin
@Tag(name = "Portal pacijenta", description = "Pacijent vidi svoj karton i svoje preglede")
@SecurityRequirement(name = "bearerAuth")
public class PatientPortalController {

    @Autowired
    private PatientPortalService patientPortalService;

    @GetMapping("/medical-record")
    @PreAuthorize("hasAuthority('ROLE_PATIENT')")
    @Operation(summary = "Elektronski karton trenutno ulogovanog pacijenta")
    public ResponseEntity<PatientResponse> getMedicalRecord(Principal principal) {
        return ResponseEntity.ok(patientPortalService.getCurrentPatient(principal.getName()));
    }

    @GetMapping("/examinations")
    @PreAuthorize("hasAuthority('ROLE_PATIENT')")
    @Operation(summary = "Pregledi trenutno ulogovanog pacijenta")
    public ResponseEntity<List<ExaminationResponse>> getExaminations(Principal principal) {
        return ResponseEntity.ok(patientPortalService.getCurrentPatientExaminations(principal.getName()));
    }
}
