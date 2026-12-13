package com.qt.hospital_equipment_tracking.service;

import com.qt.hospital_equipment_tracking.dto.request.MovementRequest;
import com.qt.hospital_equipment_tracking.dto.response.EquipmentDetailResponse;
import com.qt.hospital_equipment_tracking.dto.response.EquipmentMovementHistoryResponse;
import com.qt.hospital_equipment_tracking.exception.BusinessRuleViolationException;
import com.qt.hospital_equipment_tracking.mapper.EquipmentMovementHistoryMapper;
import com.qt.hospital_equipment_tracking.model.Equipment;
import com.qt.hospital_equipment_tracking.model.Room;
import com.qt.hospital_equipment_tracking.model.UserAccount;
import com.qt.hospital_equipment_tracking.model.enums.UsageStatus;
import com.qt.hospital_equipment_tracking.repository.EquipmentMovementHistoryRepository;
import com.qt.hospital_equipment_tracking.service.support.CurrentUserProvider;
import com.qt.hospital_equipment_tracking.service.support.EntityLookup;
import com.qt.hospital_equipment_tracking.service.support.EquipmentHistoryRecorder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EquipmentMovementService {
    private final EntityLookup entityLookup;
    private final CurrentUserProvider currentUserProvider;
    private final EquipmentHistoryRecorder equipmentHistoryRecorder;
    private final EquipmentMovementHistoryRepository movementHistoryRepository;
    private final EquipmentMovementHistoryMapper movementHistoryMapper;
    private final EquipmentService equipmentService;

    public EquipmentMovementService(EntityLookup entityLookup, CurrentUserProvider currentUserProvider, EquipmentHistoryRecorder equipmentHistoryRecorder, EquipmentMovementHistoryRepository movementHistoryRepository, EquipmentMovementHistoryMapper movementHistoryMapper, EquipmentService equipmentService) {
        this.entityLookup = entityLookup;
        this.currentUserProvider = currentUserProvider;
        this.equipmentHistoryRecorder = equipmentHistoryRecorder;
        this.movementHistoryRepository = movementHistoryRepository;
        this.movementHistoryMapper = movementHistoryMapper;
        this.equipmentService = equipmentService;
    }

    @Transactional
    public EquipmentDetailResponse moveEquipment(Long equipmentId, MovementRequest request){
        // 1. Retrieve
        Equipment equipment = entityLookup.getEquipmentOrThrow(equipmentId);

        // 2. Validate movement eligibility
        if (!Boolean.TRUE.equals(equipment.getMobile())) {
            throw new BusinessRuleViolationException("Non-mobile equipment cannot be moved");
        }

        if (equipment.getUsageStatus() != UsageStatus.IDLE){
            throw new BusinessRuleViolationException("Only idle equipment can be moved");
        }

        // 3. Retrieve current and destination rooms
        Room fromRoom = equipment.getCurrentRoom();

        Room toRoom = entityLookup.getRoomOrThrow(request.getToRoomId());


        // 4. Prevent movement to the same room
        if (fromRoom != null && fromRoom.getId().equals(toRoom.getId())) {
            throw new BusinessRuleViolationException("Equipment is already in the destination room");
        }

        // 5. Retrieve current user and timestamp
        UserAccount currentUser = currentUserProvider.getCurrentUser();

        LocalDateTime now = LocalDateTime.now();

        // 6. Update equipment location
        equipment.setCurrentRoom(toRoom);

        // 7. Record movement history
        equipmentHistoryRecorder.recordMovement(
                equipment,
                fromRoom,
                toRoom,
                currentUser,
                now,
                request.getNotes()
        );


        // 8. Return updated equipment details
        return equipmentService.getEquipmentById(equipmentId);
    }

    @Transactional(readOnly = true)
    public List<EquipmentMovementHistoryResponse> getMovementHistory(Long equipmentId) {
        entityLookup.getEquipmentOrThrow(equipmentId);

        return movementHistoryRepository.findByEquipmentIdOrderByMovedAtDesc(equipmentId)
                .stream()
                .map(movementHistoryMapper::toResponse)
                .toList();
    }
}