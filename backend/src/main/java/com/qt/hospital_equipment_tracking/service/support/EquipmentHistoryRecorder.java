package com.qt.hospital_equipment_tracking.service.support;

import com.qt.hospital_equipment_tracking.model.*;
import com.qt.hospital_equipment_tracking.model.enums.*;
import com.qt.hospital_equipment_tracking.repository.EquipmentAssignmentHistoryRepository;
import com.qt.hospital_equipment_tracking.repository.EquipmentMovementHistoryRepository;
import com.qt.hospital_equipment_tracking.repository.EquipmentStatusHistoryRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class EquipmentHistoryRecorder {

    private final EquipmentAssignmentHistoryRepository assignmentHistoryRepository;
    private final EquipmentStatusHistoryRepository statusHistoryRepository;
    private final EquipmentMovementHistoryRepository movementHistoryRepository;

    public EquipmentHistoryRecorder(EquipmentAssignmentHistoryRepository assignmentHistoryRepository, EquipmentStatusHistoryRepository statusHistoryRepository, EquipmentMovementHistoryRepository movementHistoryRepository) {
        this.assignmentHistoryRepository = assignmentHistoryRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.movementHistoryRepository = movementHistoryRepository;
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

    public void recordStatusChange(
            Equipment equipment,
            EquipmentStatusAction action,
            UsageStatus previousUsageStatus,
            CleaningStatus previousCleaningStatus,
            RepairStatus previousRepairStatus,
            UserAccount changedByUser,
            LocalDateTime changedAt,
            String notes) {

        boolean usageChanged = previousUsageStatus != equipment.getUsageStatus();

        boolean cleaningChanged = previousCleaningStatus != equipment.getCleaningStatus();

        boolean repairChanged = previousRepairStatus != equipment.getRepairStatus();

        EquipmentStatusHistory history =
                new EquipmentStatusHistory(
                        equipment,
                        action,

                        usageChanged ? previousUsageStatus : null,
                        usageChanged ? equipment.getUsageStatus() : null,

                        cleaningChanged ? previousCleaningStatus : null,
                        cleaningChanged ? equipment.getCleaningStatus() : null,

                        repairChanged ? previousRepairStatus : null,
                        repairChanged ? equipment.getRepairStatus() : null,

                        changedByUser,
                        changedAt,
                        notes
                );

        statusHistoryRepository.save(history);
    }
    public void recordMovement(
            Equipment equipment,
            Room fromRoom,
            Room toRoom,
            UserAccount movedByUser,
            LocalDateTime movedAt,
            String notes) {

        EquipmentMovementHistory history =
                new EquipmentMovementHistory(
                        equipment,
                        fromRoom,
                        toRoom,
                        movedByUser,
                        movedAt,
                        notes
                );

        movementHistoryRepository.save(history);
    }

}