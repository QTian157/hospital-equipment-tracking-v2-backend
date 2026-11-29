package com.qt.hospital_equipment_tracking.service;

import com.qt.hospital_equipment_tracking.dto.request.CreateEquipmentRequest;
import com.qt.hospital_equipment_tracking.dto.response.EquipmentDetailResponse;
import com.qt.hospital_equipment_tracking.dto.response.EquipmentListResponse;
import com.qt.hospital_equipment_tracking.exception.DuplicateResourceException;
import com.qt.hospital_equipment_tracking.exception.ResourceNotFoundException;
import com.qt.hospital_equipment_tracking.mapper.EquipmentMapper;
import com.qt.hospital_equipment_tracking.model.*;
import com.qt.hospital_equipment_tracking.model.enums.*;
import com.qt.hospital_equipment_tracking.repository.*;
import com.qt.hospital_equipment_tracking.service.support.CurrentUserProvider;
import com.qt.hospital_equipment_tracking.service.support.EntityLookup;
import com.qt.hospital_equipment_tracking.service.support.EquipmentHistoryRecorder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final EquipmentMapper equipmentMapper;

    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final EntityLookup entityLookup;

    private final EquipmentHistoryRecorder equipmentHistoryRecorder;
    private final CurrentUserProvider currentUserProvider;

    public EquipmentService(EquipmentRepository equipmentRepository, EquipmentMapper equipmentMapper, MaintenanceRecordRepository maintenanceRecordRepository, EntityLookup entityLookup, EquipmentHistoryRecorder equipmentHistoryRecorder, CurrentUserProvider currentUserProvider) {
        this.equipmentRepository = equipmentRepository;
        this.equipmentMapper = equipmentMapper;
        this.maintenanceRecordRepository =  maintenanceRecordRepository;
        this.entityLookup = entityLookup;
        this.equipmentHistoryRecorder = equipmentHistoryRecorder;
        this.currentUserProvider = currentUserProvider;
    }

    public EquipmentDetailResponse getEquipmentById(Long id){
        Equipment equipment =  entityLookup.getEquipmentOrThrow(id);

        LocalDateTime nextScheduledAt = maintenanceRecordRepository
                .findFirstByEquipmentIdAndMaintenanceStatusAndScheduledAtAfterOrderByScheduledAtAsc(
                        id,
                        MaintenanceStatus.SCHEDULED,
                        LocalDateTime.now())
                .map(MaintenanceRecord::getScheduledAt)
                .orElse(null);
        return equipmentMapper.toDetailResponse(equipment, nextScheduledAt);
    }
    @Transactional
    public EquipmentDetailResponse createEquipment(CreateEquipmentRequest request) {
        // 1. Check duplicate asset tag and serial number
        if (equipmentRepository.existsByAssetTag(request.getAssetTag())) {
            throw new DuplicateResourceException(
                    "Asset tag already exists: " + request.getAssetTag());
        }

        if (equipmentRepository.existsBySerialNumber(request.getSerialNumber())) {
            throw new DuplicateResourceException(
                    "Serial number already exists: " + request.getSerialNumber());
        }
        // 2. Resolve related entities
        Department department = entityLookup.getDepartmentOrThrow(request.getDepartmentId());
        Room currentRoom = request.getCurrentRoomId() != null ? entityLookup.getRoomOrThrow(request.getCurrentRoomId()) : null;
        Person assignedPerson = request.getAssignedPersonId() != null ? entityLookup.getActivePersonOrThrow(request.getAssignedPersonId()) : null;

        // 3. Create equipment
        Equipment newEquipment = new Equipment();
        // 4. Set basic fields
        newEquipment.setName(request.getName());
        newEquipment.setAssetTag(request.getAssetTag());
        newEquipment.setSerialNumber(request.getSerialNumber());
        newEquipment.setType(request.getType());
        newEquipment.setCategory(request.getCategory());
        newEquipment.setMobile(request.getMobile());
        newEquipment.setRequiresCleaning(request.getRequiresCleaning());

        newEquipment.setDepartment(department);
        newEquipment.setCurrentRoom(currentRoom);
        newEquipment.setAssignedPerson(assignedPerson);

        // 5. Initialize lifecycle statuses
        newEquipment.setRepairStatus(RepairStatus.ACTIVE);
        newEquipment.setUsageStatus(UsageStatus.IDLE);
        newEquipment.setCleaningStatus(request.getRequiresCleaning()
                ? CleaningStatus.CLEAN
                : CleaningStatus.NOT_REQUIRED);

        // 6. Set relationships
        LocalDateTime nextScheduledAt = null;
        LocalDateTime now = LocalDateTime.now();
        if (assignedPerson != null) {
            newEquipment.setAssignedAt(now);
        }

        // 7. Save equipment
        Equipment savedEquipment = equipmentRepository.save(newEquipment);

        // 8. Create assignment history if needed
        if (assignedPerson != null) {
            Person fromPerson = null;
            UserAccount currentUser = currentUserProvider.getCurrentUser();

            equipmentHistoryRecorder.recordAssignment(
                            savedEquipment,
                            fromPerson,
                            assignedPerson,
                            AssignmentAction.ASSIGN,
                            currentUser,
                            now,
                            null
                    );
        }
        // 9. Return response
        return equipmentMapper.toDetailResponse(savedEquipment, nextScheduledAt);

    }
}
