
package com.qt.hospital_equipment_tracking.service;

import com.qt.hospital_equipment_tracking.dto.request.MovementRequest;
import com.qt.hospital_equipment_tracking.exception.BusinessRuleViolationException;
import com.qt.hospital_equipment_tracking.mapper.EquipmentMovementHistoryMapper;
import com.qt.hospital_equipment_tracking.model.*;
import com.qt.hospital_equipment_tracking.model.enums.UsageStatus;
import com.qt.hospital_equipment_tracking.repository.EquipmentMovementHistoryRepository;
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
class EquipmentMovementServiceTest {

    @Mock
    private EntityLookup entityLookup;

    @Mock
    private CurrentUserProvider currentUserProvider;

    @Mock
    private EquipmentHistoryRecorder equipmentHistoryRecorder;

    @Mock
    private EquipmentMovementHistoryRepository movementHistoryRepository;

    @Mock
    private EquipmentMovementHistoryMapper movementHistoryMapper;

    @Mock
    private EquipmentService equipmentService;

    @InjectMocks
    private EquipmentMovementService movementService;

    private Equipment equipment;
    private MovementRequest request;
    private Department department;
    private Room fromRoom;
    private Room toRoom;

    @BeforeEach
    void setUp() {

        department = new Department();

        fromRoom = mock(Room.class);
        toRoom = mock(Room.class);

        equipment = new Equipment();
        equipment.setMobile(true);
        equipment.setUsageStatus(UsageStatus.IDLE);
        equipment.setDepartment(department);
        equipment.setCurrentRoom(fromRoom);

        request = new MovementRequest();
        request.setToRoomId(2L);
        request.setNotes("Transfer equipment");

        when(entityLookup.getEquipmentOrThrow(1L))
                .thenReturn(equipment);
    }


    // TEST 1: Move equipment successfully

    @Test
    void moveEquipment_success() {

        // Arrange
        UserAccount currentUser = new UserAccount();

        when(fromRoom.getId()).thenReturn(1L);
        when(toRoom.getId()).thenReturn(2L);

        when(entityLookup.getRoomOrThrow(2L))
                .thenReturn(toRoom);

        when(currentUserProvider.getCurrentUser())
                .thenReturn(currentUser);

        // Act
        movementService.moveEquipment(1L, request);

        // Assert
        assertEquals(toRoom, equipment.getCurrentRoom());
        assertEquals(department, equipment.getDepartment());
        assertEquals(UsageStatus.IDLE, equipment.getUsageStatus());

        verify(equipmentHistoryRecorder).recordMovement(
                eq(equipment),
                eq(fromRoom),
                eq(toRoom),
                eq(currentUser),
                any(LocalDateTime.class),
                eq(request.getNotes())
        );
    }


    // TEST 2: Non-mobile equipment cannot be moved

    @Test
    void moveEquipment_nonMobile_throwsException() {

        // Arrange
        equipment.setMobile(false);

        // Act & Assert
        assertThrows(
                BusinessRuleViolationException.class,
                () -> movementService.moveEquipment(1L, request)
        );

        assertEquals(fromRoom, equipment.getCurrentRoom());

        verifyNoInteractions(equipmentHistoryRecorder);
    }


    // TEST 3: Equipment in use cannot be moved

    @Test
    void moveEquipment_inUse_throwsException() {

        // Arrange
        equipment.setUsageStatus(UsageStatus.IN_USE);

        // Act & Assert
        assertThrows(
                BusinessRuleViolationException.class,
                () -> movementService.moveEquipment(1L, request)
        );

        assertEquals(fromRoom, equipment.getCurrentRoom());

        verifyNoInteractions(equipmentHistoryRecorder);
    }


    // TEST 4: Cannot move equipment to the same room

    @Test
    void moveEquipment_sameRoom_throwsException() {

        // Arrange
        when(fromRoom.getId()).thenReturn(2L);

        when(entityLookup.getRoomOrThrow(2L))
                .thenReturn(fromRoom);

        // Act & Assert
        assertThrows(
                BusinessRuleViolationException.class,
                () -> movementService.moveEquipment(1L, request)
        );

        assertEquals(fromRoom, equipment.getCurrentRoom());

        verifyNoInteractions(equipmentHistoryRecorder);
    }
}
