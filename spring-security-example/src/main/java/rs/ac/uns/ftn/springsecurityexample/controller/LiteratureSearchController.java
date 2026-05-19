package rs.ac.uns.ftn.springsecurityexample.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.uns.ftn.springsecurityexample.dto.LiteratureReindexResponse;
import rs.ac.uns.ftn.springsecurityexample.dto.LiteratureSearchRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.LiteratureSearchResponse;
import rs.ac.uns.ftn.springsecurityexample.service.semantic.LiteratureSearchService;

@RestController
@RequestMapping(value = "/api/literature", produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin
@Tag(name = "Strucna literatura", description = "Semanticka pretraga naucnih radova za ORL izvestaje")
@SecurityRequirement(name = "bearerAuth")
public class LiteratureSearchController {

    private final LiteratureSearchService literatureSearchService;

    public LiteratureSearchController(LiteratureSearchService literatureSearchService) {
        this.literatureSearchService = literatureSearchService;
    }

    @PostMapping("/search")
    @PreAuthorize("hasAnyAuthority('ROLE_DOCTOR', 'ROLE_ADMIN')")
    @Operation(summary = "Semanticka pretraga naucnih radova")
    public ResponseEntity<LiteratureSearchResponse> search(@Valid @RequestBody LiteratureSearchRequest request) {
        return ResponseEntity.ok(literatureSearchService.search(request.getQuery()));
    }

    @PostMapping("/reindex")
    @PreAuthorize("hasAnyAuthority('ROLE_DOCTOR', 'ROLE_ADMIN')")
    @Operation(summary = "Rucno ponovno indeksiranje naucnih radova")
    public ResponseEntity<LiteratureReindexResponse> reindex() {
        return ResponseEntity.ok(literatureSearchService.reindex());
    }
}
