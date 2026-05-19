package rs.ac.uns.ftn.springsecurityexample.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.uns.ftn.springsecurityexample.dto.PediatricDosageCalculationRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.PediatricDosageCalculationResponse;
import rs.ac.uns.ftn.springsecurityexample.dto.PediatricDosageProductResponse;
import rs.ac.uns.ftn.springsecurityexample.service.calculator.PediatricDosageCalculatorService;

import java.util.List;

@RestController
@RequestMapping(value = "/api/pediatric-dosage", produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin
@Tag(name = "Pedijatrijski kalkulator", description = "Demo kalkulator terapijskih doza za ORL pedijatriju")
@SecurityRequirement(name = "bearerAuth")
public class PediatricDosageCalculatorController {

    private final PediatricDosageCalculatorService calculatorService;

    public PediatricDosageCalculatorController(PediatricDosageCalculatorService calculatorService) {
        this.calculatorService = calculatorService;
    }

    @GetMapping("/products")
    @PreAuthorize("hasAnyAuthority('ROLE_DOCTOR', 'ROLE_ADMIN')")
    @Operation(summary = "Lista dostupnih preparata za demo kalkulator")
    public ResponseEntity<List<PediatricDosageProductResponse>> products() {
        return ResponseEntity.ok(calculatorService.getProducts());
    }

    @PostMapping("/calculate")
    @PreAuthorize("hasAnyAuthority('ROLE_DOCTOR', 'ROLE_ADMIN')")
    @Operation(summary = "Izračunavanje demo pedijatrijske doze")
    public ResponseEntity<PediatricDosageCalculationResponse> calculate(
            @Valid @RequestBody PediatricDosageCalculationRequest request
    ) {
        return ResponseEntity.ok(calculatorService.calculate(request));
    }
}
