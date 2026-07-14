package com.example.cab_app_backend.controller;

import com.example.cab_app_backend.dto.VehicleRequest;
import com.example.cab_app_backend.model.Vehicle;
import com.example.cab_app_backend.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @PostMapping("/driver/add")
    public ResponseEntity<Vehicle> addVehicle(
            Authentication authentication,
            @Valid @RequestBody VehicleRequest request
    ) {
        Vehicle vehicle = vehicleService.addVehicle(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(vehicle);
    }

    @GetMapping("/driver/my")
    public ResponseEntity<List<Vehicle>> getMyVehicles(Authentication authentication) {
        return ResponseEntity.ok(vehicleService.getMyVehicles(authentication.getName()));
    }

    @PutMapping("/driver/update/{vehicleId}")
    public ResponseEntity<Vehicle> updateMyVehicle(
            Authentication authentication,
            @PathVariable String vehicleId,
            @Valid @RequestBody VehicleRequest request
    ) {
        return ResponseEntity.ok(
                vehicleService.updateMyVehicle(authentication.getName(), vehicleId, request)
        );
    }

    @DeleteMapping("/driver/delete/{vehicleId}")
    public ResponseEntity<Void> deleteMyVehicle(
            Authentication authentication,
            @PathVariable String vehicleId
    ) {
        vehicleService.deleteMyVehicle(authentication.getName(), vehicleId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/admin/all")
    public ResponseEntity<List<Vehicle>> getAllVehicles() {
        return ResponseEntity.ok(vehicleService.getAllVehicles());
    }

    @GetMapping("/admin/pending")
    public ResponseEntity<List<Vehicle>> getPendingVehicles() {
        return ResponseEntity.ok(vehicleService.getPendingVehicles());
    }

    @PutMapping("/admin/approve/{vehicleId}")
    public ResponseEntity<Vehicle> approveVehicle(@PathVariable String vehicleId) {
        return ResponseEntity.ok(vehicleService.approveVehicle(vehicleId));
    }

    @PutMapping("/admin/reject/{vehicleId}")
    public ResponseEntity<Vehicle> rejectVehicle(@PathVariable String vehicleId) {
        return ResponseEntity.ok(vehicleService.rejectVehicle(vehicleId));
    }

    @GetMapping("/approved/available")
    public ResponseEntity<List<Vehicle>> getApprovedAvailableVehicles() {
        return ResponseEntity.ok(vehicleService.getApprovedAvailableVehicles());
    }

    @PutMapping("/admin/availability/{vehicleId}/{availability}")
    public ResponseEntity<Vehicle> updateAvailability(
            @PathVariable String vehicleId,
            @PathVariable int availability
    ) {
        return ResponseEntity.ok(vehicleService.updateAvailability(vehicleId, availability));
    }

    @PutMapping("/admin/update/{vehicleId}")
    public ResponseEntity<Vehicle> adminUpdateVehicle(
            @PathVariable String vehicleId,
            @Valid @RequestBody VehicleRequest request
    ) {
        return ResponseEntity.ok(vehicleService.adminUpdateVehicle(vehicleId, request));
    }

    @DeleteMapping("/admin/delete/{vehicleId}")
    public ResponseEntity<Void> adminDeleteVehicle(@PathVariable String vehicleId) {
        vehicleService.adminDeleteVehicle(vehicleId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/available-approved")
    public ResponseEntity<List<Vehicle>> getAvailableApprovedVehicles() {
        return ResponseEntity.ok(vehicleService.getAvailableApprovedVehicles());
    }

    @GetMapping("/{vehicleId}")
    public ResponseEntity<Vehicle> getVehicleById(@PathVariable String vehicleId) {
        return ResponseEntity.ok(vehicleService.getVehicleById(vehicleId));
    }

    @GetMapping("/driver/{vehicleId}")
    public ResponseEntity<Vehicle> getMyVehicleById(
            Authentication authentication,
            @PathVariable String vehicleId
    ) {
        return ResponseEntity.ok(
                vehicleService.getMyVehicleById(authentication.getName(), vehicleId)
        );
    }
}