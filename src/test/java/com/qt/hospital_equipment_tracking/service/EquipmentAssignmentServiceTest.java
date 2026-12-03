
package com.qt.hospital_equipment_tracking.service;

import com.qt.hospital_equipment_tracking.dto.request.AssignmentRequest;
import com.qt.hospital_equipment_tracking.dto.request.UnassignRequest;
import com.qt.hospital_equipment_tracking.mapper.EquipmentAssignmentHistoryMapper;
import com.qt.hospital_equipment_tracking.model.Equipment;
import com.qt.hospital_equipment_tracking.model.Person;
import com.qt.hospital_equipment_tracking.model.UserAccount;
import com.qt.hospital_equipment_tracking.model.enums.AssignmentAction;
import com.qt.hospital_equipment_tracking.repository.EquipmentAssignmentHistoryRepository;
import com.qt.hospital_equipment_tracking.service.support.CurrentUserProvider;
import com.qt.hospital_equipment_tracking.service.support.EntityLookup;
import com.qt.hospital_equipment_tracking.service.support.EquipmentHistoryRecorder;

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
class EquipmentAssignmentServiceTest {

    @Mock
    private EntityLookup entityLookup;

    @Mock
    private CurrentUserProvider currentUserProvider;

    @Mock
    private EquipmentHistoryRecorder equipmentHistoryRecorder;

    @Mock
    private EquipmentAssignmentHistoryRepository assignmentHistoryRepository;

    @Mock
    private EquipmentAssignmentHistoryMapper assignmentHistoryMapper;

    @Mock
    private EquipmentService equipmentService;

    @InjectMocks
    private EquipmentAssignmentService assignmentService;

    private Equipment equipment;
    private Person fromPerson;
    private Person toPerson;
    private UserAccount currentUser;
    private AssignmentRequest assignmentRequest;
    private UnassignRequest unassignRequest;

    @BeforeEach
    void setUp() {

        equipment = new Equipment();
        fromPerson = mock(Person.class);
        toPerson = mock(Person.class);
        currentUser = new UserAccount();

        assignmentRequest = new AssignmentRequest();
        assignmentRequest.setPersonId(2L);
        assignmentRequest.setNotes("Assign equipment");

        unassignRequest = new UnassignRequest();
        unassignRequest.setNotes("Unassign equipment");

        when(entityLookup.getEquipmentOrThrow(1L))
                .thenReturn(equipment);

        when(currentUserProvider.getCurrentUser())
                .thenReturn(currentUser);
    }


    // TEST 1: Assign equipment successfully

    @Test
    void assignEquipment_success() {

        // Arrange
        when(entityLookup.getActivePersonOrThrow(2L))
                .thenReturn(toPerson);

        // Act
        assignmentService.assignEquipment(1L, assignmentRequest);

        // Assert
        assertEquals(toPerson, equipment.getAssignedPerson());
        assertNotNull(equipment.getAssignedAt());

        verify(equipmentHistoryRecorder).recordAssignment(
                eq(equipment),
                isNull(),
                eq(toPerson),
                eq(AssignmentAction.ASSIGN),
                eq(currentUser),
                any(LocalDateTime.class),
                eq(assignmentRequest.getNotes())
        );
    }


    // TEST 2: Reassign equipment successfully

    @Test
    void reassignEquipment_success() {

        // Arrange
        LocalDateTime previousAssignedAt =
                LocalDateTime.now().minusDays(1);

        equipment.setAssignedPerson(fromPerson);
        equipment.setAssignedAt(previousAssignedAt);

        when(fromPerson.getId()).thenReturn(1L);
        when(toPerson.getId()).thenReturn(2L);

        when(entityLookup.getActivePersonOrThrow(2L))
                .thenReturn(toPerson);

        // Act
        assignmentService.reassignEquipment(1L, assignmentRequest);

        // Assert
        assertEquals(toPerson, equipment.getAssignedPerson());
        assertNotNull(equipment.getAssignedAt());
        assertTrue(equipment.getAssignedAt()
                .isAfter(previousAssignedAt));

        verify(equipmentHistoryRecorder).recordAssignment(
                eq(equipment),
                eq(fromPerson),
                eq(toPerson),
                eq(AssignmentAction.REASSIGN),
                eq(currentUser),
                any(LocalDateTime.class),
                eq(assignmentRequest.getNotes())
        );
    }


    // TEST 3: Unassign equipment successfully

    @Test
    void unassignEquipment_success() {

        // Arrange
        equipment.setAssignedPerson(fromPerson);
        equipment.setAssignedAt(LocalDateTime.now().minusDays(1));

        // Act
        assignmentService.unassignEquipment(1L, unassignRequest);

        // Assert
        assertNull(equipment.getAssignedPerson());
        assertNull(equipment.getAssignedAt());

        verify(equipmentHistoryRecorder).recordAssignment(
                eq(equipment),
                eq(fromPerson),
                isNull(),
                eq(AssignmentAction.UNASSIGN),
                eq(currentUser),
                any(LocalDateTime.class),
                eq(unassignRequest.getNotes())
        );
    }
}
