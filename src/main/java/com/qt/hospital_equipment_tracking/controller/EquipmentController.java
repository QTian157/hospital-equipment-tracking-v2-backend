package com.qt.hospital_equipment_tracking.controller;

import com.qt.hospital_equipment_tracking.dto.request.CreateEquipmentRequest;
import com.qt.hospital_equipment_tracking.dto.request.EquipmentSearchRequest;
import com.qt.hospital_equipment_tracking.dto.request.MovementRequest;
import com.qt.hospital_equipment_tracking.dto.request.UpdateEquipmentRequest;
import com.qt.hospital_equipment_tracking.dto.response.*;
import com.qt.hospital_equipment_tracking.service.EquipmentMovementService;
import com.qt.hospital_equipment_tracking.service.EquipmentService;
import com.qt.hospital_equipment_tracking.dto.request.AssignmentRequest;
import com.qt.hospital_equipment_tracking.dto.request.UnassignRequest;
import com.qt.hospital_equipment_tracking.service.EquipmentAssignmentService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {

    private final EquipmentService equipmentService;
    private final EquipmentMovementService equipmentMovementService;
    private final EquipmentAssignmentService equipmentAssignmentService;


    public EquipmentController(
            EquipmentService equipmentService,
            EquipmentMovementService equipmentMovementService,
            EquipmentAssignmentService equipmentAssignmentService) {
        this.equipmentService = equipmentService;
        this.equipmentMovementService = equipmentMovementService;
        this.equipmentAssignmentService = equipmentAssignmentService;
    }

    // Equipment CRUD API

    @GetMapping
    public ResponseEntity<PageResponse<EquipmentListResponse>> searchEquipment(
            @Valid @ModelAttribute EquipmentSearchRequest request) {

        return ResponseEntity.ok(equipmentService.searchEquipment(request));
    }

    @GetMapping("/summary")
    public ResponseEntity<EquipmentSummaryResponse> getEquipmentSummary() {

        return ResponseEntity.ok(equipmentService.getEquipmentSummary());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EquipmentDetailResponse> getEquipmentById(
            @PathVariable Long id) {

        return ResponseEntity.ok(equipmentService.getEquipmentById(id));
    }

    @PostMapping
    public ResponseEntity<EquipmentDetailResponse> createEquipment(
            @Valid @RequestBody CreateEquipmentRequest request) {

        EquipmentDetailResponse response = equipmentService.createEquipment(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EquipmentDetailResponse> updateEquipment(
            @PathVariable Long id,
            @Valid @RequestBody UpdateEquipmentRequest request) {

        return ResponseEntity.ok(equipmentService.updateEquipment(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEquipment(
            @PathVariable Long id) {

        equipmentService.deleteEquipment(id);

        return ResponseEntity.noContent().build();
    }

    // Equipment Movement API

    @PostMapping("/{id}/movements")
    public ResponseEntity<EquipmentDetailResponse> moveEquipment(
            @PathVariable Long id,
            @Valid @RequestBody MovementRequest request){
        return ResponseEntity.ok(equipmentMovementService.moveEquipment(id, request));
    }
    @GetMapping("/{id}/movements")
    public ResponseEntity<List<EquipmentMovementHistoryResponse>> getMovementHistory(
            @PathVariable Long id) {

        return ResponseEntity.ok(equipmentMovementService.getMovementHistory(id));
    }


    // Equipment Assignment API

    @PostMapping("/{id}/assignments")
    public ResponseEntity<EquipmentDetailResponse> assignEquipment(
            @PathVariable Long id,
            @Valid @RequestBody AssignmentRequest request) {

        return ResponseEntity.ok(equipmentAssignmentService.assignEquipment(id, request));
    }

    @PostMapping("/{id}/reassign")
    public ResponseEntity<EquipmentDetailResponse> reassignEquipment(
            @PathVariable Long id,
            @Valid @RequestBody AssignmentRequest request) {

        return ResponseEntity.ok(equipmentAssignmentService.reassignEquipment(id, request));
    }

    @PostMapping("/{id}/unassign")
    public ResponseEntity<EquipmentDetailResponse> unassignEquipment(
            @PathVariable Long id,
            @Valid @RequestBody UnassignRequest request) {

        return ResponseEntity.ok(equipmentAssignmentService.unassignEquipment(id, request));
    }

    @GetMapping("/{id}/assignments")
    public ResponseEntity<List<EquipmentAssignmentHistoryResponse>> getAssignmentHistory(
            @PathVariable Long id) {

        return ResponseEntity.ok(equipmentAssignmentService.getAssignmentHistory(id));
    }

}