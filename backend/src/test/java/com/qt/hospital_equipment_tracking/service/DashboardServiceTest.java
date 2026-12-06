package com.qt.hospital_equipment_tracking.service;

import com.qt.hospital_equipment_tracking.dto.response.DashboardResponse;
import com.qt.hospital_equipment_tracking.dto.response.EquipmentSummaryResponse;
import com.qt.hospital_equipment_tracking.dto.response.MaintenanceSummaryResponse;
import com.qt.hospital_equipment_tracking.mapper.RecentActivityMapper;
import com.qt.hospital_equipment_tracking.repository.EquipmentAssignmentHistoryRepository;
import com.qt.hospital_equipment_tracking.repository.EquipmentMovementHistoryRepository;
import com.qt.hospital_equipment_tracking.repository.EquipmentRepository;
import com.qt.hospital_equipment_tracking.repository.EquipmentStatusHistoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DashboardServiceTest {
    @Mock
    private EquipmentRepository equipmentRepository;

    @Mock
    private EquipmentService equipmentService;

    @Mock
    private MaintenanceService maintenanceService;

    @Mock
    private EquipmentStatusHistoryRepository statusHistoryRepository;

    @Mock
    private EquipmentMovementHistoryRepository movementHistoryRepository;

    @Mock
    private EquipmentAssignmentHistoryRepository assignmentHistoryRepository;

    @Mock
    private RecentActivityMapper recentActivityMapper;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void getDashboard_calculatesReadinessPercentage() {

        // Arrange
        EquipmentSummaryResponse equipmentSummary =
                new EquipmentSummaryResponse(10L, 6L, 2L, 2L);

        MaintenanceSummaryResponse maintenanceSummary =
                new MaintenanceSummaryResponse(0L, 0L, 0L, 0L);

        when(equipmentService.getEquipmentSummary())
                .thenReturn(equipmentSummary);

        when(maintenanceService.getMaintenanceSummary())
                .thenReturn(maintenanceSummary);

        // Act
        DashboardResponse response = dashboardService.getDashboard();

        // Assert
        assertEquals(60.0, response.getReadinessPercentage());
    }

    @Test
    void getDashboard_handlesEmptyEquipment() {

        // Arrange
        EquipmentSummaryResponse equipmentSummary =
                new EquipmentSummaryResponse(0L, 0L, 0L, 0L);

        MaintenanceSummaryResponse maintenanceSummary =
                new MaintenanceSummaryResponse(0L, 0L, 0L, 0L);

        when(equipmentService.getEquipmentSummary())
                .thenReturn(equipmentSummary);

        when(maintenanceService.getMaintenanceSummary())
                .thenReturn(maintenanceSummary);

        // Act
        DashboardResponse response = dashboardService.getDashboard();

        // Assert
        assertEquals(0.0, response.getReadinessPercentage());
        assertTrue(response.getUsageCounts().isEmpty());
        assertTrue(response.getRecentActivities().isEmpty());
    }
}
