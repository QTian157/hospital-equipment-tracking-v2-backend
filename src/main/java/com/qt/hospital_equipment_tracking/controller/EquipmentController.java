package com.qt.hospital_equipment_tracking.controller;

import com.qt.hospital_equipment_tracking.dto.request.CreateEquipmentRequest;
import com.qt.hospital_equipment_tracking.dto.request.EquipmentSearchRequest;
import com.qt.hospital_equipment_tracking.dto.request.UpdateEquipmentRequest;
import com.qt.hospital_equipment_tracking.dto.response.EquipmentDetailResponse;
import com.qt.hospital_equipment_tracking.dto.response.EquipmentListResponse;
import com.qt.hospital_equipment_tracking.dto.response.EquipmentSummaryResponse;
import com.qt.hospital_equipment_tracking.dto.response.PageResponse;
import com.qt.hospital_equipment_tracking.service.EquipmentService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {

    private final EquipmentService equipmentService;

    public EquipmentController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<EquipmentListResponse>> searchEquipment(
            @Valid @ModelAttribute EquipmentSearchRequest request) {

        return ResponseEntity.ok(
                equipmentService.searchEquipment(request));
    }

    @GetMapping("/summary")
    public ResponseEntity<EquipmentSummaryResponse> getEquipmentSummary() {

        return ResponseEntity.ok(
                equipmentService.getEquipmentSummary());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EquipmentDetailResponse> getEquipmentById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                equipmentService.getEquipmentById(id));
    }

    @PostMapping
    public ResponseEntity<EquipmentDetailResponse> createEquipment(
            @Valid @RequestBody CreateEquipmentRequest request) {

        EquipmentDetailResponse response =
                equipmentService.createEquipment(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EquipmentDetailResponse> updateEquipment(
            @PathVariable Long id,
            @Valid @RequestBody UpdateEquipmentRequest request) {

        return ResponseEntity.ok(
                equipmentService.updateEquipment(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEquipment(
            @PathVariable Long id) {

        equipmentService.deleteEquipment(id);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}