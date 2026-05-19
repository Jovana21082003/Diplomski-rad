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
import rs.ac.uns.ftn.springsecurityexample.dto.CreateRoomRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.RoomResponse;
import rs.ac.uns.ftn.springsecurityexample.model.RoomType;
import rs.ac.uns.ftn.springsecurityexample.service.RoomManagementService;

import java.util.List;

@RestController
@RequestMapping(value = "/api/rooms", produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin
@Tag(name = "Prostorije", description = "Sobe, sale i ordinacije po odeljenjima")
@SecurityRequirement(name = "bearerAuth")
public class RoomManagementController {

    @Autowired
    private RoomManagementService roomManagementService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Dodavanje prostorije")
    public ResponseEntity<RoomResponse> create(@Valid @RequestBody CreateRoomRequest request) {
        return new ResponseEntity<>(roomManagementService.create(request), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lista prostorija uz opcioni filter po odeljenju ili tipu")
    public ResponseEntity<List<RoomResponse>> findAll(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) RoomType roomType) {
        return ResponseEntity.ok(roomManagementService.findAll(departmentId, roomType));
    }
}
