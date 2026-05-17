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
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.springsecurityexample.dto.CancelOperationRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.CreateOperationReportRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.CreateOperationRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.OperationAdvancePaymentRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.OperationResponse;
import rs.ac.uns.ftn.springsecurityexample.dto.PatientResponse;
import rs.ac.uns.ftn.springsecurityexample.service.OperationManagementService;

import java.util.List;

@RestController
@RequestMapping(value = "/api/operations", produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin
@Tag(name = "Operacije", description = "Planiranje, potvrda i otkazivanje operacija")
@SecurityRequirement(name = "bearerAuth")
public class OperationManagementController {

    @Autowired
    private OperationManagementService operationManagementService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Kreiranje operacije u statusu čekanja potvrde")
    public ResponseEntity<OperationResponse> create(@Valid @RequestBody CreateOperationRequest request) {
        return new ResponseEntity<>(operationManagementService.create(request), HttpStatus.CREATED);
    }

    @PatchMapping("/{operationId}/advance-payment")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Potvrda ili poništavanje evidencije o uplati avansa")
    public ResponseEntity<OperationResponse> confirmAdvancePayment(
            @PathVariable Long operationId,
            @Valid @RequestBody OperationAdvancePaymentRequest request) {
        return ResponseEntity.ok(operationManagementService.confirmAdvancePayment(operationId, request));
    }

    @PostMapping("/{operationId}/confirm")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Konačna potvrda operacije kada su ispunjeni svi uslovi")
    public ResponseEntity<OperationResponse> confirm(@PathVariable Long operationId) {
        return ResponseEntity.ok(operationManagementService.confirmOperation(operationId));
    }

    @PatchMapping("/{operationId}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Otkazivanje operacije")
    public ResponseEntity<OperationResponse> cancel(
            @PathVariable Long operationId,
            @RequestBody(required = false) CancelOperationRequest request) {
        return ResponseEntity.ok(operationManagementService.cancel(operationId, request));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lista operacija za ulogovanog korisnika")
    public ResponseEntity<List<OperationResponse>> findAll(Authentication authentication) {
        return ResponseEntity.ok(operationManagementService.findAllForUser(authentication.getName()));
    }

    @GetMapping("/{operationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Operacija po ID-u")
    public ResponseEntity<OperationResponse> findById(@PathVariable Long operationId, Authentication authentication) {
        return ResponseEntity.ok(operationManagementService.findById(operationId, authentication.getName()));
    }

    @PostMapping("/{operationId}/report")
    @PreAuthorize("hasAuthority('ROLE_DOCTOR')")
    @Operation(summary = "Dodavanje operativnog izvestaja")
    public ResponseEntity<PatientResponse> addReport(
            @PathVariable Long operationId,
            @Valid @RequestBody CreateOperationReportRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(operationManagementService.addReport(operationId, request, authentication.getName()));
    }
}
