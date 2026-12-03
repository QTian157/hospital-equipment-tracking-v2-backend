package com.qt.hospital_equipment_tracking.controller;

import com.qt.hospital_equipment_tracking.dto.request.*;
import com.qt.hospital_equipment_tracking.dto.response.MaintenanceDetailResponse;
import com.qt.hospital_equipment_tracking.dto.response.MaintenanceListResponse;
import com.qt.hospital_equipment_tracking.dto.response.MaintenanceSummaryResponse;
import com.qt.hospital_equipment_tracking.service.MaintenanceService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/maintenance")
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    public MaintenanceController(
            MaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    // Maintenance Query API

    @GetMapping
    public ResponseEntity<List<MaintenanceListResponse>> getAllMaintenance() {

        return ResponseEntity.ok(maintenanceService.getAllMaintenance());
    }

    @GetMapping("/summary")
    public ResponseEntity<MaintenanceSummaryResponse> getMaintenanceSummary() {

        return ResponseEntity.ok(maintenanceService.getMaintenanceSummary());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MaintenanceDetailResponse> getMaintenanceById(@PathVariable Long id) {

        return ResponseEntity.ok(maintenanceService.getMaintenanceById(id));
    }

    @GetMapping("/equipment/{equipmentId}")
    public ResponseEntity<List<MaintenanceListResponse>> getMaintenanceByEquipmentId(@PathVariable Long equipmentId) {

        return ResponseEntity.ok(
                maintenanceService.getMaintenanceByEquipmentId(equipmentId));
    }

    // Maintenance CRUD API

    @PostMapping
    public ResponseEntity<MaintenanceDetailResponse> createMaintenance(@Valid @RequestBody CreateMaintenanceRequest request) {

        MaintenanceDetailResponse response = maintenanceService.createMaintenance(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MaintenanceDetailResponse> updateMaintenance(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMaintenanceRequest request) {

        return ResponseEntity.ok(maintenanceService.updateMaintenance(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMaintenance(
            @PathVariable Long id) {

        maintenanceService.deleteMaintenance(id);

        return ResponseEntity.noContent().build();
    }

    // Maintenance Lifecycle API

    @PostMapping("/{id}/start")
    public ResponseEntity<MaintenanceDetailResponse> startMaintenance(
            @PathVariable Long id,
            @Valid @RequestBody StartMaintenanceRequest request) {

        return ResponseEntity.ok(
                maintenanceService.startMaintenance(id, request));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<MaintenanceDetailResponse> completeMaintenance(
            @PathVariable Long id,
            @Valid @RequestBody CompleteMaintenanceRequest request) {

        return ResponseEntity.ok(maintenanceService.completeMaintenance(id, request));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<MaintenanceDetailResponse> cancelMaintenance(
            @PathVariable Long id,
            @Valid @RequestBody CancelMaintenanceRequest request) {

        return ResponseEntity.ok(maintenanceService.cancelMaintenance(id, request));
    }
}