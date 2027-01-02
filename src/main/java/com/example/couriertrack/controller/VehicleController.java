package com.example.couriertrack.controller;

import com.example.couriertrack.dto.vehicle.VehicleRequest;
import com.example.couriertrack.dto.vehicle.VehicleResponse;
import com.example.couriertrack.service.VehicleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;

    @GetMapping
    public ResponseEntity<List<VehicleResponse>> getAllVehicles(
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.ok(
                vehicleService.getAllVehicles(userId)
        );
    }

    @GetMapping("/active")
    public ResponseEntity<List<VehicleResponse>> getActiveVehicles(
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.ok(
                vehicleService.getActiveVehicles(userId)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponse> getVehicleById(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.ok(
                vehicleService.getVehicleById(id, userId)
        );
    }

    @PostMapping
    public ResponseEntity<VehicleResponse> createVehicle(
            @Valid @RequestBody VehicleRequest request,
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vehicleService.createVehicle(request, userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleResponse> updateVehicle(
            @PathVariable Long id,
            @Valid @RequestBody VehicleRequest request,
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.ok(
                vehicleService.updateVehicle(id, request, userId)
        );
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<VehicleResponse> deactivateVehicle(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.ok(
                vehicleService.deactivateVehicle(id, userId)
        );
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<VehicleResponse> activateVehicle(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.ok(
                vehicleService.activateVehicle(id, userId)
        );
    }
}