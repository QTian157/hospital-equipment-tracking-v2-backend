package com.qt.hospital_equipment_tracking.service;

import com.qt.hospital_equipment_tracking.dto.request.LifecycleActionRequest;
import com.qt.hospital_equipment_tracking.exception.BusinessRuleViolationException;
import com.qt.hospital_equipment_tracking.model.Equipment;
import com.qt.hospital_equipment_tracking.model.enums.*;
import com.qt.hospital_equipment_tracking.repository.EquipmentRepository;
import com.qt.hospital_equipment_tracking.service.support.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipmentLifecycleServiceTest {

    @Mock
    private EquipmentRepository equipmentRepository;

    @Mock
    private EntityLookup entityLookup;

    @Mock
    private EquipmentHistoryRecorder equipmentHistoryRecorder;

    @Mock
    private CurrentUserProvider currentUserProvider;

    @Mock
    private EquipmentService equipmentService;

    @InjectMocks
    private EquipmentLifecycleService equipmentLifecycleService;

    private Equipment equipment;
    private LifecycleActionRequest request;

    @BeforeEach
    void setUp() {

        equipment = new Equipment();
        equipment.setRequiresCleaning(true);
        equipment.setUsageStatus(UsageStatus.IDLE);
        equipment.setCleaningStatus(CleaningStatus.CLEAN);
        equipment.setRepairStatus(RepairStatus.ACTIVE);

        request = new LifecycleActionRequest();

        when(entityLookup.getEquipmentOrThrow(1L))
                .thenReturn(equipment);
    }


    // TEST 1: Start using available equipment

    @Test
    void startUse_success() {

        // Act
        equipmentLifecycleService.startUse(1L, request);

        // Assert
        assertEquals(UsageStatus.IN_USE,
                equipment.getUsageStatus());

        verify(equipmentRepository).save(equipment);
    }


    // TEST 2: Cannot use dirty equipment

    @Test
    void startUse_dirtyEquipment_throwsException() {

        // Arrange
        equipment.setCleaningStatus(CleaningStatus.DIRTY);

        // Act & Assert
        assertThrows(
                BusinessRuleViolationException.class,
                () -> equipmentLifecycleService.startUse(1L, request)
        );

        verify(equipmentRepository, never())
                .save(any(Equipment.class));
    }


    // TEST 3: End use and mark equipment dirty

    @Test
    void endUse_requiresCleaning_setsDirty() {

        // Arrange
        equipment.setUsageStatus(UsageStatus.IN_USE);

        // Act
        equipmentLifecycleService.endUse(1L, request);

        // Assert
        assertEquals(UsageStatus.IDLE,
                equipment.getUsageStatus());

        assertEquals(CleaningStatus.DIRTY,
                equipment.getCleaningStatus());

        verify(equipmentRepository).save(equipment);
    }


    // TEST 4: Start cleaning

    @Test
    void startCleaning_success() {

        // Arrange
        equipment.setCleaningStatus(CleaningStatus.DIRTY);

        // Act
        equipmentLifecycleService.startCleaning(1L, request);

        // Assert
        assertEquals(CleaningStatus.IN_CLEANING,
                equipment.getCleaningStatus());

        verify(equipmentRepository).save(equipment);
    }


    // TEST 5: Complete cleaning

    @Test
    void completeCleaning_success() {

        // Arrange
        equipment.setCleaningStatus(CleaningStatus.IN_CLEANING);

        // Act
        equipmentLifecycleService.completeCleaning(1L, request);

        // Assert
        assertEquals(CleaningStatus.CLEAN,
                equipment.getCleaningStatus());

        verify(equipmentRepository).save(equipment);
    }
}