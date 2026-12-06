package com.qt.hospital_equipment_tracking.service;

import com.qt.hospital_equipment_tracking.dto.request.*;
import com.qt.hospital_equipment_tracking.dto.response.MaintenanceDetailResponse;
import com.qt.hospital_equipment_tracking.dto.response.MaintenanceListResponse;
import com.qt.hospital_equipment_tracking.dto.response.MaintenanceSummaryResponse;
import com.qt.hospital_equipment_tracking.exception.BadRequestException;
import com.qt.hospital_equipment_tracking.exception.BusinessRuleViolationException;
import com.qt.hospital_equipment_tracking.mapper.MaintenanceMapper;
import com.qt.hospital_equipment_tracking.model.*;
import com.qt.hospital_equipment_tracking.model.enums.*;
import com.qt.hospital_equipment_tracking.repository.MaintenanceRecordRepository;
import com.qt.hospital_equipment_tracking.service.support.CurrentUserProvider;
import com.qt.hospital_equipment_tracking.service.support.EntityLookup;
import com.qt.hospital_equipment_tracking.service.support.EquipmentHistoryRecorder;
import com.qt.hospital_equipment_tracking.service.support.EquipmentValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class MaintenanceService {

    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final MaintenanceMapper maintenanceMapper;
    private final EntityLookup entityLookup;
    private final EquipmentValidator equipmentValidator;
    private final CurrentUserProvider currentUserProvider;
    private final EquipmentHistoryRecorder equipmentHistoryRecorder;

    public MaintenanceService(
            MaintenanceRecordRepository maintenanceRecordRepository,
            MaintenanceMapper maintenanceMapper,
            EntityLookup entityLookup,
            EquipmentValidator equipmentValidator,
            CurrentUserProvider currentUserProvider,
            EquipmentHistoryRecorder equipmentHistoryRecorder) {

        this.maintenanceRecordRepository = maintenanceRecordRepository;
        this.maintenanceMapper = maintenanceMapper;
        this.entityLookup = entityLookup;
        this.equipmentValidator = equipmentValidator;
        this.currentUserProvider = currentUserProvider;
        this.equipmentHistoryRecorder = equipmentHistoryRecorder;
    }

    public MaintenanceDetailResponse getMaintenanceById(Long id) {

        MaintenanceRecord maintenanceRecord =
                entityLookup.getMaintenanceRecordOrThrow(id);

        return maintenanceMapper.toDetailResponse(maintenanceRecord);
    }

    public List<MaintenanceListResponse> getMaintenanceByEquipmentId(
            Long equipmentId) {

        // 1. Verify equipment exists
        entityLookup.getEquipmentOrThrow(equipmentId);

        // 2. Retrieve maintenance records
        return maintenanceRecordRepository
                .findByEquipmentIdOrderByCreatedAtDesc(equipmentId)
                .stream()
                .map(maintenanceMapper::toListResponse)
                .toList();
    }

    private void validateMaintenanceStart(Equipment equipment) {

        // 1. Equipment must be idle
        equipmentValidator.validateIdle(equipment);

        // 2. Equipment must be active
        equipmentValidator.validateActive(equipment);

        // 3. Equipment cannot be undergoing cleaning
        if (equipment.getCleaningStatus() == CleaningStatus.IN_CLEANING) {
            throw new BusinessRuleViolationException(
                    "Equipment cannot start maintenance while cleaning is in progress");
        }

        // 4. Equipment cannot have another in-progress maintenance
        if (maintenanceRecordRepository
                .existsByEquipmentIdAndMaintenanceStatus(
                        equipment.getId(),
                        MaintenanceStatus.IN_PROGRESS)) {

            throw new BusinessRuleViolationException(
                    "Equipment already has an in-progress maintenance record");
        }
    }

    @Transactional
    public MaintenanceDetailResponse createMaintenance(
            CreateMaintenanceRequest request) {

        // 1. Retrieve equipment
        Equipment equipment = entityLookup.getEquipmentOrThrow(request.getEquipmentId());

        // 2. Retrieve requested-by person
        Person requestedByPerson = entityLookup.getActivePersonOrThrow(request.getRequestedByPersonId());

        // 3. Validate maintenance scheduling
        boolean startImmediately = Boolean.TRUE.equals(request.getStartImmediately());

        if (startImmediately && request.getScheduledAt() != null) {
            throw new BadRequestException("Immediate maintenance cannot have a scheduled date");
        }

        if (!startImmediately && request.getScheduledAt() == null) {
            throw new BadRequestException("Scheduled maintenance requires a scheduled date");
        }

        // 4. Create maintenance record
        MaintenanceRecord maintenanceRecord = new MaintenanceRecord();

        maintenanceRecord.setEquipment(equipment);
        maintenanceRecord.setMaintenanceType(request.getMaintenanceType());
        maintenanceRecord.setRequestedByPerson(requestedByPerson);
        maintenanceRecord.setDescription(request.getDescription());
        maintenanceRecord.setNotes(request.getNotes());
        maintenanceRecord.setScheduledAt(request.getScheduledAt());

        // 5. Determine maintenance status
        if (startImmediately) {

            validateMaintenanceStart(equipment);

            UserAccount currentUser = currentUserProvider.getCurrentUser();

            LocalDateTime now = LocalDateTime.now();

            maintenanceRecord.setMaintenanceStatus(MaintenanceStatus.IN_PROGRESS);

            maintenanceRecord.setStartedAt(now);

            RepairStatus previousRepairStatus = equipment.getRepairStatus();

            equipment.setRepairStatus(RepairStatus.IN_REPAIR);

            equipmentHistoryRecorder.recordStatusChange(
                    equipment,
                    EquipmentStatusAction.START_MAINTENANCE,
                    equipment.getUsageStatus(),
                    equipment.getCleaningStatus(),
                    previousRepairStatus,
                    currentUser,
                    now,
                    request.getNotes()
            );

        } else {

            maintenanceRecord.setMaintenanceStatus(MaintenanceStatus.SCHEDULED);
        }

        // 6. Save maintenance record
        MaintenanceRecord savedRecord = maintenanceRecordRepository.save(maintenanceRecord);

        // 7. Return maintenance details
        return maintenanceMapper.toDetailResponse(savedRecord);
    }

    @Transactional
    public MaintenanceDetailResponse startMaintenance(Long id, StartMaintenanceRequest request) {

        // 1. Retrieve maintenance record
        MaintenanceRecord maintenanceRecord = entityLookup.getMaintenanceRecordOrThrow(id);

        // 2. Validate maintenance status
        if (maintenanceRecord.getMaintenanceStatus() != MaintenanceStatus.SCHEDULED) {
            throw new BusinessRuleViolationException("Only scheduled maintenance can be started.");
        }

        // 3. Retrieve and validate equipment
        Equipment equipment = maintenanceRecord.getEquipment();

        validateMaintenanceStart(equipment);

        // 4. Retrieve current user and timestamp
        UserAccount currentUser = currentUserProvider.getCurrentUser();

        LocalDateTime now = LocalDateTime.now();

        // 5. Capture previous repair status
        RepairStatus previousRepairStatus = equipment.getRepairStatus();

        // 6. Update maintenance record
        maintenanceRecord.setStartedAt(now);
        maintenanceRecord.setMaintenanceStatus(MaintenanceStatus.IN_PROGRESS);
        if (request.getNotes() != null && !request.getNotes().isBlank()) {

            String existingNotes = maintenanceRecord.getNotes();

            if (existingNotes == null || existingNotes.isBlank()) {
                maintenanceRecord.setNotes(request.getNotes());
            } else {
                maintenanceRecord.setNotes(
                        existingNotes + "\n" + request.getNotes());
            }
        }

        // 7. Update equipment repair status
        equipment.setRepairStatus(RepairStatus.IN_REPAIR);

        // 8. Record equipment status history
        equipmentHistoryRecorder.recordStatusChange(
                equipment,
                EquipmentStatusAction.START_MAINTENANCE,
                equipment.getUsageStatus(),
                equipment.getCleaningStatus(),
                previousRepairStatus,
                currentUser,
                now,
                request.getNotes()
        );

        // 9. Return maintenance details
        return maintenanceMapper.toDetailResponse(maintenanceRecord);
    }

    @Transactional
    public MaintenanceDetailResponse completeMaintenance(Long id, CompleteMaintenanceRequest request) {

        // 1. Retrieve maintenance record
        MaintenanceRecord maintenanceRecord = entityLookup.getMaintenanceRecordOrThrow(id);

        // 2. Validate maintenance status
        if (maintenanceRecord.getMaintenanceStatus() != MaintenanceStatus.IN_PROGRESS) {
            throw new BusinessRuleViolationException("Only in-progress maintenance can be completed.");
        }

        // 3. Retrieve and validate equipment
        Equipment equipment = maintenanceRecord.getEquipment();

        if (equipment.getRepairStatus() != RepairStatus.IN_REPAIR) {
            throw new BusinessRuleViolationException("Equipment must be under repair.");
        }

        // 4. Retrieve current user and timestamp
        UserAccount currentUser = currentUserProvider.getCurrentUser();
        LocalDateTime now = LocalDateTime.now();

        // 5. Capture previous repair status
        RepairStatus previousRepairStatus = equipment.getRepairStatus();

        // 6. Update maintenance record
        maintenanceRecord.setMaintenanceStatus(MaintenanceStatus.COMPLETED);

        maintenanceRecord.setCompletedAt(now);

        maintenanceRecord.setPerformedBy(request.getPerformedBy());

        if (request.getNotes() != null && !request.getNotes().isBlank()) {

            String existingNotes = maintenanceRecord.getNotes();

            if (existingNotes == null || existingNotes.isBlank()) {
                maintenanceRecord.setNotes(request.getNotes());
            } else {
                maintenanceRecord.setNotes(
                        existingNotes + "\n" + request.getNotes());
            }
        }

        // 7. Update equipment
        equipment.setRepairStatus(RepairStatus.ACTIVE);

        equipment.setLastMaintenanceAt(now);

        // 8. Record equipment status history
        equipmentHistoryRecorder.recordStatusChange(
                equipment,
                EquipmentStatusAction.COMPLETE_MAINTENANCE,
                equipment.getUsageStatus(),
                equipment.getCleaningStatus(),
                previousRepairStatus,
                currentUser,
                now,
                request.getNotes()
        );

        // 9. Return maintenance details
        return maintenanceMapper.toDetailResponse(maintenanceRecord);
    }
    @Transactional
    public MaintenanceDetailResponse cancelMaintenance(Long id, CancelMaintenanceRequest request) {

        // 1. Retrieve maintenance record
        MaintenanceRecord maintenanceRecord = entityLookup.getMaintenanceRecordOrThrow(id);

        // 2. Validate maintenance status
        if (maintenanceRecord.getMaintenanceStatus() != MaintenanceStatus.SCHEDULED) {
            throw new BusinessRuleViolationException("Only scheduled maintenance can be canceled.");
        }

        // 3. Update maintenance record
        maintenanceRecord.setMaintenanceStatus(MaintenanceStatus.CANCELED);

        maintenanceRecord.setCanceledAt(LocalDateTime.now());


        // 4. Update notes if provided

        if (request.getNotes() != null && !request.getNotes().isBlank()) {

            String existingNotes = maintenanceRecord.getNotes();

            if (existingNotes == null || existingNotes.isBlank()) {
                maintenanceRecord.setNotes(request.getNotes());
            } else {
                maintenanceRecord.setNotes(
                        existingNotes + "\n" + request.getNotes());
            }
        }

        // 5. Return maintenance details
        return maintenanceMapper.toDetailResponse(maintenanceRecord);
    }
    @Transactional
    public MaintenanceDetailResponse updateMaintenance(Long id, UpdateMaintenanceRequest request) {

        // 1. Retrieve maintenance record
        MaintenanceRecord maintenanceRecord = entityLookup.getMaintenanceRecordOrThrow(id);

        // 2. Validate maintenance status
        if (maintenanceRecord.getMaintenanceStatus() != MaintenanceStatus.SCHEDULED) {
            throw new BusinessRuleViolationException("Only scheduled maintenance can be updated.");
        }

        // 3. Retrieve and validate requested-by person
        Person requestedByPerson = entityLookup.getActivePersonOrThrow(request.getRequestedByPersonId());

        // 4. Update maintenance record
        maintenanceRecord.setMaintenanceType(request.getMaintenanceType());

        maintenanceRecord.setRequestedByPerson(requestedByPerson);

        maintenanceRecord.setScheduledAt(request.getScheduledAt());

        maintenanceRecord.setDescription(request.getDescription());

        maintenanceRecord.setNotes(request.getNotes());

        // 5. Return maintenance details
        return maintenanceMapper.toDetailResponse(maintenanceRecord);
    }

    @Transactional
    public void deleteMaintenance(Long id) {

        // 1. Retrieve maintenance record
        MaintenanceRecord maintenanceRecord = entityLookup.getMaintenanceRecordOrThrow(id);

        // 2. Validate maintenance status
        if (maintenanceRecord.getMaintenanceStatus() != MaintenanceStatus.SCHEDULED) {
            throw new BusinessRuleViolationException("Only scheduled maintenance can be deleted.");
        }

        // 3. Delete maintenance record
        maintenanceRecordRepository.delete(maintenanceRecord);
    }

    public List<MaintenanceListResponse> getAllMaintenance() {

        return maintenanceRecordRepository.findAll()
                .stream()
                .map(maintenanceMapper::toListResponse)
                .toList();
    }

    public MaintenanceSummaryResponse getMaintenanceSummary() {

        // 1. Define time range
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextWeek = now.plusDays(7);

        // 2. Count upcoming maintenance
        long upcoming = maintenanceRecordRepository
                .countByMaintenanceStatusAndScheduledAtBetween(MaintenanceStatus.SCHEDULED, now, nextWeek);

        // 3. Count overdue maintenance
        long overdue = maintenanceRecordRepository
                .countByMaintenanceStatusAndScheduledAtBefore(MaintenanceStatus.SCHEDULED, now);

        // 4. Count in-progress maintenance
        long inProgress = maintenanceRecordRepository
                .countByMaintenanceStatus(MaintenanceStatus.IN_PROGRESS);

        // 5. Count completed maintenance
        long completed = maintenanceRecordRepository
                .countByMaintenanceStatus(MaintenanceStatus.COMPLETED);

        // 6. Return summary
        return new MaintenanceSummaryResponse(
                upcoming,
                overdue,
                inProgress,
                completed);
    }


}