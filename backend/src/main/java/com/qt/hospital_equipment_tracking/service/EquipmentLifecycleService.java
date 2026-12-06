package com.qt.hospital_equipment_tracking.service;

import com.qt.hospital_equipment_tracking.dto.request.LifecycleActionRequest;
import com.qt.hospital_equipment_tracking.dto.response.EquipmentDetailResponse;
import com.qt.hospital_equipment_tracking.exception.BusinessRuleViolationException;
import com.qt.hospital_equipment_tracking.model.Equipment;
import com.qt.hospital_equipment_tracking.model.UserAccount;
import com.qt.hospital_equipment_tracking.model.enums.CleaningStatus;
import com.qt.hospital_equipment_tracking.model.enums.EquipmentStatusAction;
import com.qt.hospital_equipment_tracking.model.enums.RepairStatus;
import com.qt.hospital_equipment_tracking.model.enums.UsageStatus;
import com.qt.hospital_equipment_tracking.repository.EquipmentRepository;
import com.qt.hospital_equipment_tracking.service.support.CurrentUserProvider;
import com.qt.hospital_equipment_tracking.service.support.EntityLookup;
import com.qt.hospital_equipment_tracking.service.support.EquipmentHistoryRecorder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.qt.hospital_equipment_tracking.dto.response.EquipmentStatusHistoryResponse;
import com.qt.hospital_equipment_tracking.mapper.EquipmentStatusHistoryMapper;
import com.qt.hospital_equipment_tracking.repository.EquipmentStatusHistoryRepository;

import java.util.List;

import java.time.LocalDateTime;

@Service
@Transactional
public class EquipmentLifecycleService {

    private final EquipmentRepository equipmentRepository;
    private final EntityLookup entityLookup;
    private final EquipmentHistoryRecorder equipmentHistoryRecorder;
    private final CurrentUserProvider currentUserProvider;
    private final EquipmentService equipmentService;
    private final EquipmentStatusHistoryRepository statusHistoryRepository;
    private final EquipmentStatusHistoryMapper statusHistoryMapper;

    public EquipmentLifecycleService(
            EquipmentRepository equipmentRepository,
            EntityLookup entityLookup,
            EquipmentHistoryRecorder equipmentHistoryRecorder,
            CurrentUserProvider currentUserProvider,
            EquipmentService equipmentService,
            EquipmentStatusHistoryRepository statusHistoryRepository,
            EquipmentStatusHistoryMapper statusHistoryMapper) {

        this.equipmentRepository = equipmentRepository;
        this.entityLookup = entityLookup;
        this.equipmentHistoryRecorder = equipmentHistoryRecorder;
        this.currentUserProvider = currentUserProvider;
        this.equipmentService = equipmentService;
        this.statusHistoryRepository = statusHistoryRepository;
        this.statusHistoryMapper = statusHistoryMapper;
    }

    public EquipmentDetailResponse startUse(Long id, LifecycleActionRequest request){
        // 1. Get equipment
        Equipment equipment = entityLookup.getEquipmentOrThrow(id);

        // 2. Validate business rules
        validateIdle(equipment);
        validateActive(equipment);
        validateCleaningReady(equipment);

        // 3. Capture previous statuses
        UsageStatus previousUsageStatus = equipment.getUsageStatus();
        CleaningStatus previousCleaningStatus = equipment.getCleaningStatus();
        RepairStatus previousRepairStatus = equipment.getRepairStatus();


        // 4. Get operation information
        UserAccount currentUser = currentUserProvider.getCurrentUser();
        LocalDateTime now = LocalDateTime.now();

        // 5. Update equipment status
        equipment.setUsageStatus(UsageStatus.IN_USE);

        // 6. Save equipment
        equipmentRepository.save(equipment);

        // 7. Record status history
        equipmentHistoryRecorder.recordStatusChange(
                equipment,
                EquipmentStatusAction.START_USE,
                previousUsageStatus,
                previousCleaningStatus,
                previousRepairStatus,
                currentUser,
                now,
                request.getNotes()
        );


        // 8. Return updated equipment
        return equipmentService.getEquipmentById(id);
    }
    public EquipmentDetailResponse endUse(
            Long id, LifecycleActionRequest request) {

        // 1. Get equipment
        Equipment equipment = entityLookup.getEquipmentOrThrow(id);

        // 2. Validate business rules
        validateInUse(equipment);

        // 3. Capture previous statuses
        UsageStatus previousUsageStatus = equipment.getUsageStatus();
        CleaningStatus previousCleaningStatus = equipment.getCleaningStatus();
        RepairStatus previousRepairStatus = equipment.getRepairStatus();

        // 4. Get operation information
        UserAccount currentUser = currentUserProvider.getCurrentUser();
        LocalDateTime now = LocalDateTime.now();

        // 5. Update equipment statuses
        equipment.setUsageStatus(UsageStatus.IDLE);

        if (equipment.getRequiresCleaning()) {
            equipment.setCleaningStatus(CleaningStatus.DIRTY);
        }

        // 6. Save equipment
        equipmentRepository.save(equipment);

        // 7. Record status history
        equipmentHistoryRecorder.recordStatusChange(
                equipment,
                EquipmentStatusAction.END_USE,
                previousUsageStatus,
                previousCleaningStatus,
                previousRepairStatus,
                currentUser,
                now,
                request.getNotes()
        );

        // 8. Return updated equipment
        return equipmentService.getEquipmentById(id);
    }

    public EquipmentDetailResponse reportContamination(
            Long id, LifecycleActionRequest request) {

        // 1. Get equipment
        Equipment equipment = entityLookup.getEquipmentOrThrow(id);

        // 2. Validate business rules
        validateIdle(equipment);
        validateActive(equipment);
        validateRequiresCleaning(equipment);
        validateClean(equipment);

        // 3. Capture previous statuses
        UsageStatus previousUsageStatus = equipment.getUsageStatus();
        CleaningStatus previousCleaningStatus = equipment.getCleaningStatus();
        RepairStatus previousRepairStatus = equipment.getRepairStatus();

        // 4. Get operation information
        UserAccount currentUser = currentUserProvider.getCurrentUser();
        LocalDateTime now = LocalDateTime.now();

        // 5. Update equipment status
        equipment.setCleaningStatus(CleaningStatus.DIRTY);

        // 6. Save equipment
        equipmentRepository.save(equipment);

        // 7. Record status history
        equipmentHistoryRecorder.recordStatusChange(
                equipment,
                EquipmentStatusAction.REPORT_CONTAMINATION,
                previousUsageStatus,
                previousCleaningStatus,
                previousRepairStatus,
                currentUser,
                now,
                request.getNotes()
        );

        // 8. Return updated equipment
        return equipmentService.getEquipmentById(id);
    }

    public EquipmentDetailResponse startCleaning(
            Long id, LifecycleActionRequest request) {

        // 1. Get equipment
        Equipment equipment = entityLookup.getEquipmentOrThrow(id);

        // 2. Validate business rules
        validateIdle(equipment);
        validateActive(equipment);
        validateRequiresCleaning(equipment);
        validateDirty(equipment);

        // 3. Capture previous statuses
        UsageStatus previousUsageStatus = equipment.getUsageStatus();
        CleaningStatus previousCleaningStatus = equipment.getCleaningStatus();
        RepairStatus previousRepairStatus = equipment.getRepairStatus();

        // 4. Get operation information
        UserAccount currentUser = currentUserProvider.getCurrentUser();
        LocalDateTime now = LocalDateTime.now();

        // 5. Update equipment status
        equipment.setCleaningStatus(CleaningStatus.IN_CLEANING);

        // 6. Save equipment
        equipmentRepository.save(equipment);

        // 7. Record status history
        equipmentHistoryRecorder.recordStatusChange(
                equipment,
                EquipmentStatusAction.START_CLEANING,
                previousUsageStatus,
                previousCleaningStatus,
                previousRepairStatus,
                currentUser,
                now,
                request.getNotes()
        );

        // 8. Return updated equipment
        return equipmentService.getEquipmentById(id);
    }

    public EquipmentDetailResponse completeCleaning(
            Long id, LifecycleActionRequest request) {

        // 1. Get equipment
        Equipment equipment = entityLookup.getEquipmentOrThrow(id);

        // 2. Validate business rules
        validateIdle(equipment);
        validateActive(equipment);
        validateRequiresCleaning(equipment);
        validateInCleaning(equipment);

        // 3. Capture previous statuses
        UsageStatus previousUsageStatus = equipment.getUsageStatus();
        CleaningStatus previousCleaningStatus = equipment.getCleaningStatus();
        RepairStatus previousRepairStatus = equipment.getRepairStatus();

        // 4. Get operation information
        UserAccount currentUser = currentUserProvider.getCurrentUser();
        LocalDateTime now = LocalDateTime.now();

        // 5. Update equipment status
        equipment.setCleaningStatus(CleaningStatus.CLEAN);

        // 6. Save equipment
        equipmentRepository.save(equipment);

        // 7. Record status history
        equipmentHistoryRecorder.recordStatusChange(
                equipment,
                EquipmentStatusAction.COMPLETE_CLEANING,
                previousUsageStatus,
                previousCleaningStatus,
                previousRepairStatus,
                currentUser,
                now,
                request.getNotes()
        );

        // 8. Return updated equipment
        return equipmentService.getEquipmentById(id);
    }

    public EquipmentDetailResponse cancelCleaning(
            Long id, LifecycleActionRequest request) {

        // 1. Get equipment
        Equipment equipment = entityLookup.getEquipmentOrThrow(id);

        // 2. Validate business rules
        validateIdle(equipment);
        validateActive(equipment);
        validateRequiresCleaning(equipment);
        validateInCleaning(equipment);

        // 3. Capture previous statuses
        UsageStatus previousUsageStatus = equipment.getUsageStatus();
        CleaningStatus previousCleaningStatus = equipment.getCleaningStatus();
        RepairStatus previousRepairStatus = equipment.getRepairStatus();

        // 4. Get operation information
        UserAccount currentUser = currentUserProvider.getCurrentUser();
        LocalDateTime now = LocalDateTime.now();

        // 5. Update equipment status
        equipment.setCleaningStatus(CleaningStatus.DIRTY);

        // 6. Save equipment
        equipmentRepository.save(equipment);

        // 7. Record status history
        equipmentHistoryRecorder.recordStatusChange(
                equipment,
                EquipmentStatusAction.CANCEL_CLEANING,
                previousUsageStatus,
                previousCleaningStatus,
                previousRepairStatus,
                currentUser,
                now,
                request.getNotes()
        );

        // 8. Return updated equipment
        return equipmentService.getEquipmentById(id);
    }

    @Transactional(readOnly = true)
    public List<EquipmentStatusHistoryResponse> getStatusHistory(Long equipmentId) {
        entityLookup.getEquipmentOrThrow(equipmentId);

        return statusHistoryRepository
                .findByEquipmentIdOrderByChangedAtDesc(equipmentId)
                .stream()
                .map(statusHistoryMapper::toResponse)
                .toList();
    }


    // ========================
    // Business Rule Validation
    // ========================

    private void validateIdle(Equipment equipment) {
        if (equipment.getUsageStatus() != UsageStatus.IDLE) {
            throw new BusinessRuleViolationException(
                    "Equipment is currently in use.");
        }
    }

    private void validateActive(Equipment equipment) {
        if (equipment.getRepairStatus() != RepairStatus.ACTIVE) {
            throw new BusinessRuleViolationException(
                    "Equipment is under repair.");
        }
    }

    private void validateCleaningReady(Equipment equipment) {
        if (equipment.getCleaningStatus() != CleaningStatus.CLEAN
                && equipment.getCleaningStatus() != CleaningStatus.NOT_REQUIRED) {
            throw new BusinessRuleViolationException(
                    "Equipment is not ready for use.");
        }
    }

    private void validateInUse(Equipment equipment) {
        if (equipment.getUsageStatus() != UsageStatus.IN_USE) {
            throw new BusinessRuleViolationException(
                    "Equipment is not in use.");
        }
    }

    private void validateRequiresCleaning(Equipment equipment) {
        if (!equipment.getRequiresCleaning()) {
            throw new BusinessRuleViolationException(
                    "Equipment does not require cleaning.");
        }
    }

    private void validateClean(Equipment equipment) {
        if (equipment.getCleaningStatus() != CleaningStatus.CLEAN) {
            throw new BusinessRuleViolationException(
                    "Equipment is not clean.");
        }
    }

    private void validateDirty(Equipment equipment) {
        if (equipment.getCleaningStatus() != CleaningStatus.DIRTY) {
            throw new BusinessRuleViolationException(
                    "Equipment is not dirty.");
        }
    }

    private void validateInCleaning(Equipment equipment) {
        if (equipment.getCleaningStatus() != CleaningStatus.IN_CLEANING) {
            throw new BusinessRuleViolationException(
                    "Equipment is not in cleaning.");
        }
    }

}
