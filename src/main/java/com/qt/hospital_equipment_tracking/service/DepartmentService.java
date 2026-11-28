package com.qt.hospital_equipment_tracking.service;

import com.qt.hospital_equipment_tracking.dto.response.DepartmentResponse;
import com.qt.hospital_equipment_tracking.mapper.DepartmentMapper;
import com.qt.hospital_equipment_tracking.repository.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentService {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private DepartmentMapper departmentMapper;

    public List<DepartmentResponse> getAllDepartments() {

        return departmentRepository.findAll()
                .stream()
                .map(departmentMapper::toResponse)
                .toList();
    }
}