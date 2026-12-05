package com.qt.hospital_equipment_tracking.service;

import com.qt.hospital_equipment_tracking.dto.response.DashboardResponse;
import com.qt.hospital_equipment_tracking.dto.response.EquipmentSummaryResponse;
import com.qt.hospital_equipment_tracking.dto.response.MaintenanceSummaryResponse;
import com.qt.hospital_equipment_tracking.model.Equipment;
import com.qt.hospital_equipment_tracking.model.enums.CleaningStatus;
import com.qt.hospital_equipment_tracking.model.enums.EquipmentType;
import com.qt.hospital_equipment_tracking.model.enums.RepairStatus;
import com.qt.hospital_equipment_tracking.model.enums.UsageStatus;
import com.qt.hospital_equipment_tracking.repository.EquipmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final EquipmentRepository equipmentRepository;
    private final EquipmentService equipmentService;
    private final MaintenanceService maintenanceService;

    public DashboardService(
            EquipmentRepository equipmentRepository,
            EquipmentService equipmentService,
            MaintenanceService maintenanceService) {

        this.equipmentRepository = equipmentRepository;
        this.equipmentService = equipmentService;
        this.maintenanceService = maintenanceService;
    }

    public DashboardResponse getDashboard(){
        // Get equipment and maintenance summaries
        EquipmentSummaryResponse equipmentSummary = equipmentService.getEquipmentSummary();

        MaintenanceSummaryResponse maintenanceSummary = maintenanceService.getMaintenanceSummary();


        // Calculate operational readiness
        double readinessPercentage = equipmentSummary.getTotal() == 0
                ? 0.0
                : equipmentSummary.getAvailable() * 100.0
                / equipmentSummary.getTotal();

        // Get all equipment for dashboard statistics
        List<Equipment> equipmentList = equipmentRepository.findAll();

        Map<UsageStatus, Long> usageCounts = new HashMap<>();
        Map<CleaningStatus, Long> cleaningCounts = new HashMap<>();
        Map<RepairStatus, Long> repairCounts = new HashMap<>();

        Map<String, Long> departmentCounts = new HashMap<>();
        Map<EquipmentType, Long> typeCounts = new HashMap<>();


        for (Equipment equipment : equipmentList) {
            UsageStatus usageStatus = equipment.getUsageStatus();
            CleaningStatus cleaningStatus= equipment.getCleaningStatus();
            RepairStatus repairStatus = equipment.getRepairStatus();

            usageCounts.put(usageStatus, usageCounts.getOrDefault(usageStatus, 0L) + 1);
            cleaningCounts.put(cleaningStatus, cleaningCounts.getOrDefault(cleaningStatus, 0L) + 1);
            repairCounts.put(repairStatus, repairCounts.getOrDefault(repairStatus, 0L) + 1);

            String department = equipment.getDepartment().getName();
            EquipmentType type = equipment.getType();

            departmentCounts.put(department, departmentCounts.getOrDefault(department, 0L) + 1);

            typeCounts.put(type, typeCounts.getOrDefault(type, 0L) + 1);

        }

    }
}