package com.qt.hospital_equipment_tracking.service;

import com.qt.hospital_equipment_tracking.dto.request.*;
import com.qt.hospital_equipment_tracking.exception.BusinessRuleViolationException;
import com.qt.hospital_equipment_tracking.mapper.MaintenanceMapper;
import com.qt.hospital_equipment_tracking.model.*;
import com.qt.hospital_equipment_tracking.model.enums.*;
import com.qt.hospital_equipment_tracking.repository.MaintenanceRecordRepository;
import com.qt.hospital_equipment_tracking.service.support.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MaintenanceServiceTest {

    @Mock
    private MaintenanceRecordRepository maintenanceRecordRepository;

    @Mock
    private MaintenanceMapper maintenanceMapper;

    @Mock
    private EntityLookup entityLookup;

    @Mock
    private EquipmentValidator equipmentValidator;

    @Mock
    private CurrentUserProvider currentUserProvider;

    @Mock
    private EquipmentHistoryRecorder equipmentHistoryRecorder;

    @InjectMocks
    private MaintenanceService maintenanceService;

    private Equipment equipment;
    private MaintenanceRecord maintenanceRecord;
    private UserAccount currentUser;

    @BeforeEach
    void setUp() {

        equipment = new Equipment();
        equipment.setUsageStatus(UsageStatus.IDLE);
        equipment.setCleaningStatus(CleaningStatus.DIRTY);
        equipment.setRepairStatus(RepairStatus.ACTIVE);

        maintenanceRecord = new MaintenanceRecord();
        maintenanceRecord.setEquipment(equipment);
        maintenanceRecord.setMaintenanceStatus(
                MaintenanceStatus.SCHEDULED);

        maintenanceRecord.setScheduledAt(
                LocalDateTime.now().plusDays(2));

        currentUser = new UserAccount();
    }


    // TEST 1: Start scheduled maintenance

    @Test
    void startMaintenance_success() {

        // Arrange
        StartMaintenanceRequest request =
                new StartMaintenanceRequest();

        when(entityLookup.getMaintenanceRecordOrThrow(1L))
                .thenReturn(maintenanceRecord);

        when(currentUserProvider.getCurrentUser())
                .thenReturn(currentUser);

        // Act
        maintenanceService.startMaintenance(1L, request);

        // Assert
        assertEquals(MaintenanceStatus.IN_PROGRESS,
                maintenanceRecord.getMaintenanceStatus());

        assertEquals(RepairStatus.IN_REPAIR,
                equipment.getRepairStatus());

        assertNotNull(maintenanceRecord.getStartedAt());
    }


    // TEST 2: Complete maintenance

    @Test
    void completeMaintenance_success() {

        // Arrange
        maintenanceRecord.setMaintenanceStatus(
                MaintenanceStatus.IN_PROGRESS);

        maintenanceRecord.setStartedAt(
                LocalDateTime.now().minusHours(1));

        equipment.setRepairStatus(RepairStatus.IN_REPAIR);

        CompleteMaintenanceRequest request =
                new CompleteMaintenanceRequest();

        request.setPerformedBy("Maintenance Technician");

        when(entityLookup.getMaintenanceRecordOrThrow(1L))
                .thenReturn(maintenanceRecord);

        when(currentUserProvider.getCurrentUser())
                .thenReturn(currentUser);

        // Act
        maintenanceService.completeMaintenance(1L, request);

        // Assert
        assertEquals(MaintenanceStatus.COMPLETED,
                maintenanceRecord.getMaintenanceStatus());

        assertEquals(RepairStatus.ACTIVE,
                equipment.getRepairStatus());

        assertNotNull(maintenanceRecord.getCompletedAt());

        assertEquals(maintenanceRecord.getCompletedAt(),
                equipment.getLastMaintenanceAt());
    }


    // TEST 3: Reject maintenance while cleaning

    @Test
    void startMaintenance_rejectsEquipmentInCleaning() {

        // Arrange
        equipment.setCleaningStatus(CleaningStatus.IN_CLEANING);

        StartMaintenanceRequest request =
                new StartMaintenanceRequest();

        when(entityLookup.getMaintenanceRecordOrThrow(1L))
                .thenReturn(maintenanceRecord);

        // Act & Assert
        assertThrows(
                BusinessRuleViolationException.class,
                () -> maintenanceService.startMaintenance(1L, request));

        assertEquals(MaintenanceStatus.SCHEDULED,
                maintenanceRecord.getMaintenanceStatus());

        assertEquals(RepairStatus.ACTIVE,
                equipment.getRepairStatus());
    }
}