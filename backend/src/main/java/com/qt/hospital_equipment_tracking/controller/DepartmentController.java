package com.qt.hospital_equipment_tracking.controller;


import com.qt.hospital_equipment_tracking.dto.response.DepartmentResponse;
import com.qt.hospital_equipment_tracking.service.DepartmentService;
import com.qt.hospital_equipment_tracking.service.EquipmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    public ResponseEntity<List<DepartmentResponse>> getAllDepartments() {
        List<DepartmentResponse> departmentResponseList = departmentService.getAllDepartments();

        return ResponseEntity.ok(departmentResponseList);
    }
}
