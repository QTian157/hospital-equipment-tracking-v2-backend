package com.qt.hospital_equipment_tracking.controller;

import com.qt.hospital_equipment_tracking.dto.request.LifecycleActionRequest;
import com.qt.hospital_equipment_tracking.dto.response.EquipmentDetailResponse;
import com.qt.hospital_equipment_tracking.service.EquipmentLifecycleService;

import com.qt.hospital_equipment_tracking.dto.response.EquipmentStatusHistoryResponse;
import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentLifecycleController {

    private final EquipmentLifecycleService equipmentLifecycleService;

    public EquipmentLifecycleController(
            EquipmentLifecycleService equipmentLifecycleService) {
        this.equipmentLifecycleService = equipmentLifecycleService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @PostMapping("/{id}/start-use")
    public ResponseEntity<EquipmentDetailResponse> startUse(
            @PathVariable Long id,
            @Valid @RequestBody LifecycleActionRequest request) {

        return ResponseEntity.ok(
                equipmentLifecycleService.startUse(id, request));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @PostMapping("/{id}/end-use")
    public ResponseEntity<EquipmentDetailResponse> endUse(
            @PathVariable Long id,
            @Valid @RequestBody LifecycleActionRequest request) {

        return ResponseEntity.ok(
                equipmentLifecycleService.endUse(id, request));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @PostMapping("/{id}/report-contamination")
    public ResponseEntity<EquipmentDetailResponse> reportContamination(
            @PathVariable Long id,
            @Valid @RequestBody LifecycleActionRequest request) {

        return ResponseEntity.ok(
                equipmentLifecycleService.reportContamination(id, request));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @PostMapping("/{id}/start-cleaning")
    public ResponseEntity<EquipmentDetailResponse> startCleaning(
            @PathVariable Long id,
            @Valid @RequestBody LifecycleActionRequest request) {

        return ResponseEntity.ok(
                equipmentLifecycleService.startCleaning(id, request));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @PostMapping("/{id}/complete-cleaning")
    public ResponseEntity<EquipmentDetailResponse> completeCleaning(
            @PathVariable Long id,
            @Valid @RequestBody LifecycleActionRequest request) {

        return ResponseEntity.ok(
                equipmentLifecycleService.completeCleaning(id, request));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @PostMapping("/{id}/cancel-cleaning")
    public ResponseEntity<EquipmentDetailResponse> cancelCleaning(
            @PathVariable Long id,
            @Valid @RequestBody LifecycleActionRequest request) {

        return ResponseEntity.ok(
                equipmentLifecycleService.cancelCleaning(id, request));
    }

    @GetMapping("/{id}/status-history")
    public ResponseEntity<List<EquipmentStatusHistoryResponse>> getStatusHistory(
            @PathVariable Long id) {

        return ResponseEntity.ok(equipmentLifecycleService.getStatusHistory(id));
    }
}