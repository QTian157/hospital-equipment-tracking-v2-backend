package com.qt.hospital_equipment_tracking.service;

import com.qt.hospital_equipment_tracking.dto.request.AssignmentRequest;
import com.qt.hospital_equipment_tracking.dto.request.UnassignRequest;
import com.qt.hospital_equipment_tracking.dto.response.EquipmentDetailResponse;
import com.qt.hospital_equipment_tracking.dto.response.EquipmentAssignmentHistoryResponse;
import com.qt.hospital_equipment_tracking.exception.BusinessRuleViolationException;
import com.qt.hospital_equipment_tracking.mapper.EquipmentAssignmentHistoryMapper;
import com.qt.hospital_equipment_tracking.model.Equipment;
import com.qt.hospital_equipment_tracking.model.Person;
import com.qt.hospital_equipment_tracking.model.UserAccount;
import com.qt.hospital_equipment_tracking.model.enums.AssignmentAction;
import com.qt.hospital_equipment_tracking.repository.EquipmentAssignmentHistoryRepository;
import com.qt.hospital_equipment_tracking.service.support.CurrentUserProvider;
import com.qt.hospital_equipment_tracking.service.support.EntityLookup;
import com.qt.hospital_equipment_tracking.service.support.EquipmentHistoryRecorder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EquipmentAssignmentService {

    private final EntityLookup entityLookup;
    private final CurrentUserProvider currentUserProvider;
    private final EquipmentHistoryRecorder equipmentHistoryRecorder;
    private final EquipmentService equipmentService;
    private final EquipmentAssignmentHistoryRepository assignmentHistoryRepository;
    private final EquipmentAssignmentHistoryMapper assignmentHistoryMapper;

    public EquipmentAssignmentService(
            EntityLookup entityLookup,
            CurrentUserProvider currentUserProvider,
            EquipmentHistoryRecorder equipmentHistoryRecorder,
            EquipmentService equipmentService,
            EquipmentAssignmentHistoryRepository assignmentHistoryRepository,
            EquipmentAssignmentHistoryMapper assignmentHistoryMapper) {

        this.entityLookup = entityLookup;
        this.currentUserProvider = currentUserProvider;
        this.equipmentHistoryRecorder = equipmentHistoryRecorder;
        this.equipmentService = equipmentService;
        this.assignmentHistoryRepository = assignmentHistoryRepository;
        this.assignmentHistoryMapper = assignmentHistoryMapper;
    }

    @Transactional
    public EquipmentDetailResponse assignEquipment(Long equipmentId, AssignmentRequest request) {

        // 1. Retrieve equipment
        Equipment equipment = entityLookup.getEquipmentOrThrow(equipmentId);

        // 2. Retrieve current assigned person
        Person fromPerson = equipment.getAssignedPerson();

        // 3. Validate assignment eligibility
        if (fromPerson != null) {
            throw new BusinessRuleViolationException("Equipment is already assigned");
        }

        // 4. Retrieve target person
        Person toPerson = entityLookup.getActivePersonOrThrow(request.getPersonId());

        // 5. Retrieve current user and timestamp
        UserAccount currentUser = currentUserProvider.getCurrentUser();
        LocalDateTime now = LocalDateTime.now();

        // 6. Update equipment assignment
        equipment.setAssignedPerson(toPerson);
        equipment.setAssignedAt(now);

        // 7. Record assignment history
        equipmentHistoryRecorder.recordAssignment(
                equipment,
                fromPerson,
                toPerson,
                AssignmentAction.ASSIGN,
                currentUser,
                now,
                request.getNotes()
        );


        // 8. Return updated equipment details
        return equipmentService.getEquipmentById(equipmentId);

    }

    @Transactional
    public EquipmentDetailResponse reassignEquipment(
            Long equipmentId, AssignmentRequest request) {

        // 1. Retrieve equipment
        Equipment equipment =
                entityLookup.getEquipmentOrThrow(equipmentId);

        // 2. Retrieve current assigned person
        Person fromPerson = equipment.getAssignedPerson();

        // 3. Validate reassignment eligibility
        if (fromPerson == null) {
            throw new BusinessRuleViolationException("Equipment is not currently assigned");
        }

        // 4. Retrieve and validate target person
        Person toPerson =
                entityLookup.getActivePersonOrThrow(request.getPersonId());

        if (fromPerson.getId().equals(toPerson.getId())) {
            throw new BusinessRuleViolationException("Equipment is already assigned to this person");
        }

        // 5. Retrieve current user and timestamp
        UserAccount currentUser = currentUserProvider.getCurrentUser();

        LocalDateTime now = LocalDateTime.now();

        // 6. Update equipment assignment
        equipment.setAssignedPerson(toPerson);
        equipment.setAssignedAt(now);

        // 7. Record assignment history
        equipmentHistoryRecorder.recordAssignment(
                equipment,
                fromPerson,
                toPerson,
                AssignmentAction.REASSIGN,
                currentUser,
                now,
                request.getNotes()
        );

        // 8. Return updated equipment details
        return equipmentService.getEquipmentById(equipmentId);
    }

    @Transactional
    public EquipmentDetailResponse unassignEquipment(
            Long equipmentId, UnassignRequest request) {

        // 1. Retrieve equipment
        Equipment equipment =
                entityLookup.getEquipmentOrThrow(equipmentId);

        // 2. Retrieve current assigned person
        Person fromPerson = equipment.getAssignedPerson();

        // 3. Validate unassignment eligibility
        if (fromPerson == null) {
            throw new BusinessRuleViolationException("Equipment is not currently assigned");
        }

        // 4. Retrieve current user and timestamp
        UserAccount currentUser = currentUserProvider.getCurrentUser();

        LocalDateTime now = LocalDateTime.now();

        // 5. Clear equipment assignment
        equipment.setAssignedPerson(null);
        equipment.setAssignedAt(null);

        // 6. Record assignment history
        equipmentHistoryRecorder.recordAssignment(
                equipment,
                fromPerson,
                null,
                AssignmentAction.UNASSIGN,
                currentUser,
                now,
                request.getNotes()
        );

        // 7. Return updated equipment details
        return equipmentService.getEquipmentById(equipmentId);
    }
    @Transactional(readOnly = true)
    public List<EquipmentAssignmentHistoryResponse> getAssignmentHistory(
            Long equipmentId) {

        entityLookup.getEquipmentOrThrow(equipmentId);

        return assignmentHistoryRepository
                .findByEquipmentIdOrderByChangedAtDesc(equipmentId)
                .stream()
                .map(assignmentHistoryMapper::toResponse)
                .toList();
    }

}