package com.qt.hospital_equipment_tracking.service;

import com.qt.hospital_equipment_tracking.dto.request.CreateEquipmentRequest;
import com.qt.hospital_equipment_tracking.dto.request.UpdateEquipmentRequest;
import com.qt.hospital_equipment_tracking.exception.*;
import com.qt.hospital_equipment_tracking.mapper.EquipmentMapper;
import com.qt.hospital_equipment_tracking.model.*;
import com.qt.hospital_equipment_tracking.model.enums.*;
import com.qt.hospital_equipment_tracking.repository.*;
import com.qt.hospital_equipment_tracking.service.support.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipmentServiceTest {

    @Mock
    private EquipmentRepository equipmentRepository;

    @Mock
    private EquipmentMapper equipmentMapper;

    @Mock
    private MaintenanceRecordRepository maintenanceRecordRepository;

    @Mock
    private EntityLookup entityLookup;

    @Mock
    private EquipmentHistoryRecorder equipmentHistoryRecorder;

    @Mock
    private CurrentUserProvider currentUserProvider;

    @Mock
    private EquipmentStatusHistoryRepository equipmentStatusHistoryRepository;

    @Mock
    private EquipmentMovementHistoryRepository equipmentMovementHistoryRepository;

    @Mock
    private EquipmentAssignmentHistoryRepository equipmentAssignmentHistoryRepository;

    @InjectMocks
    private EquipmentService equipmentService;

    private Equipment equipment;
    private CreateEquipmentRequest createRequest;
    private UpdateEquipmentRequest updateRequest;

    @BeforeEach
    void setUp() {

        equipment = new Equipment();
        equipment.setName("Infusion Pump");
        equipment.setAssetTag("EQ-001");
        equipment.setSerialNumber("SN-001");
        equipment.setType(EquipmentType.INFUSION_PUMP);
        equipment.setCategory(EquipmentCategory.LIFE_SUPPORT);
        equipment.setMobile(true);
        equipment.setRequiresCleaning(true);
        equipment.setUsageStatus(UsageStatus.IDLE);
        equipment.setCleaningStatus(CleaningStatus.CLEAN);
        equipment.setRepairStatus(RepairStatus.ACTIVE);

        createRequest = new CreateEquipmentRequest();
        createRequest.setName("Infusion Pump");
        createRequest.setAssetTag("EQ-001");
        createRequest.setSerialNumber("SN-001");
        createRequest.setType(EquipmentType.INFUSION_PUMP);
        createRequest.setCategory(EquipmentCategory.LIFE_SUPPORT);
        createRequest.setMobile(true);
        createRequest.setRequiresCleaning(true);
        createRequest.setDepartmentId(1L);

        updateRequest = new UpdateEquipmentRequest();
        updateRequest.setName("Updated Infusion Pump");
        updateRequest.setAssetTag("EQ-002");
        updateRequest.setSerialNumber("SN-002");
        updateRequest.setType(EquipmentType.INFUSION_PUMP);
        updateRequest.setCategory(EquipmentCategory.LIFE_SUPPORT);
    }


    // TEST 1: Duplicate equipment

    @ParameterizedTest
    @ValueSource(strings = {"assetTag", "serialNumber"})
    void createEquipment_duplicate_throwsException(String field) {

        // Arrange
        if (field.equals("assetTag")) {
            when(equipmentRepository.existsByAssetTag("EQ-001"))
                    .thenReturn(true);
        } else {
            when(equipmentRepository.existsBySerialNumber("SN-001"))
                    .thenReturn(true);
        }

        // Act & Assert
        assertThrows(
                DuplicateResourceException.class,
                () -> equipmentService.createEquipment(createRequest)
        );

        verify(equipmentRepository, never())
                .save(any(Equipment.class));
    }


    // TEST 2: Update equipment

    @Test
    void updateEquipment_preservesLifecycleStatuses() {

        // Arrange
        equipment.setUsageStatus(UsageStatus.IN_USE);

        when(entityLookup.getEquipmentOrThrow(1L))
                .thenReturn(equipment);

        // Act
        equipmentService.updateEquipment(1L, updateRequest);

        // Assert
        assertEquals("Updated Infusion Pump", equipment.getName());
        assertEquals("EQ-002", equipment.getAssetTag());
        assertEquals("SN-002", equipment.getSerialNumber());

        assertEquals(UsageStatus.IN_USE, equipment.getUsageStatus());
        assertEquals(CleaningStatus.CLEAN, equipment.getCleaningStatus());
        assertEquals(RepairStatus.ACTIVE, equipment.getRepairStatus());

        verify(equipmentRepository).save(equipment);
    }


    // TEST 3: Delete equipment successfully

    @Test
    void deleteEquipment_success() {

        // Arrange
        when(entityLookup.getEquipmentOrThrow(1L))
                .thenReturn(equipment);

        // Act
        equipmentService.deleteEquipment(1L);

        // Assert
        verify(equipmentRepository).delete(equipment);
    }


    // TEST 4: Cannot delete equipment in use

    @Test
    void deleteEquipment_inUse_throwsException() {

        // Arrange
        equipment.setUsageStatus(UsageStatus.IN_USE);

        when(entityLookup.getEquipmentOrThrow(1L))
                .thenReturn(equipment);

        // Act & Assert
        assertThrows(
                BusinessRuleViolationException.class,
                () -> equipmentService.deleteEquipment(1L)
        );

        verify(equipmentRepository, never())
                .delete(any(Equipment.class));
    }
}