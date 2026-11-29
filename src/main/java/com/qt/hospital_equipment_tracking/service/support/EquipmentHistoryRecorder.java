package com.qt.hospital_equipment_tracking.service.support;

import com.qt.hospital_equipment_tracking.model.Equipment;
import com.qt.hospital_equipment_tracking.model.EquipmentAssignmentHistory;
import com.qt.hospital_equipment_tracking.model.Person;
import com.qt.hospital_equipment_tracking.model.UserAccount;
import com.qt.hospital_equipment_tracking.model.enums.AssignmentAction;
import com.qt.hospital_equipment_tracking.repository.EquipmentAssignmentHistoryRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class EquipmentHistoryRecorder {

    private final EquipmentAssignmentHistoryRepository
            assignmentHistoryRepository;

    public EquipmentHistoryRecorder(
            EquipmentAssignmentHistoryRepository assignmentHistoryRepository) {

        this.assignmentHistoryRepository = assignmentHistoryRepository;
    }

    public void recordAssignment(
            Equipment equipment,
            Person fromPerson,
            Person toPerson,
            AssignmentAction action,
            UserAccount changedByUser,
            LocalDateTime changedAt,
            String notes) {

        EquipmentAssignmentHistory history =
                new EquipmentAssignmentHistory(
                        equipment,
                        fromPerson,
                        toPerson,
                        action,
                        changedByUser,
                        changedAt,
                        notes
                );

        assignmentHistoryRepository.save(history);
    }
}