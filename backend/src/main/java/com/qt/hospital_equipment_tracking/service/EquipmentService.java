package com.qt.hospital_equipment_tracking.service;

import com.qt.hospital_equipment_tracking.dto.request.CreateEquipmentRequest;
import com.qt.hospital_equipment_tracking.dto.request.EquipmentSearchRequest;
import com.qt.hospital_equipment_tracking.dto.request.UpdateEquipmentRequest;
import com.qt.hospital_equipment_tracking.dto.response.EquipmentDetailResponse;
import com.qt.hospital_equipment_tracking.dto.response.EquipmentListResponse;
import com.qt.hospital_equipment_tracking.dto.response.EquipmentSummaryResponse;
import com.qt.hospital_equipment_tracking.dto.response.PageResponse;
import com.qt.hospital_equipment_tracking.exception.BadRequestException;
import com.qt.hospital_equipment_tracking.exception.BusinessRuleViolationException;
import com.qt.hospital_equipment_tracking.exception.DuplicateResourceException;
import com.qt.hospital_equipment_tracking.exception.ResourceNotFoundException;
import com.qt.hospital_equipment_tracking.mapper.EquipmentMapper;
import com.qt.hospital_equipment_tracking.model.*;
import com.qt.hospital_equipment_tracking.model.enums.*;
import com.qt.hospital_equipment_tracking.repository.*;
import com.qt.hospital_equipment_tracking.repository.specification.EquipmentSpecification;
import com.qt.hospital_equipment_tracking.service.support.CurrentUserProvider;
import com.qt.hospital_equipment_tracking.service.support.EntityLookup;
import com.qt.hospital_equipment_tracking.service.support.EquipmentHistoryRecorder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final EquipmentMapper equipmentMapper;

    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final EntityLookup entityLookup;

    private final EquipmentHistoryRecorder equipmentHistoryRecorder;
    private final CurrentUserProvider currentUserProvider;

    private final EquipmentStatusHistoryRepository equipmentStatusHistoryRepository;
    private final EquipmentMovementHistoryRepository equipmentMovementHistoryRepository;
    private final EquipmentAssignmentHistoryRepository equipmentAssignmentHistoryRepository;

    public EquipmentService(
            EquipmentRepository equipmentRepository,
            EquipmentMapper equipmentMapper,
            MaintenanceRecordRepository maintenanceRecordRepository,
            EntityLookup entityLookup,
            EquipmentHistoryRecorder equipmentHistoryRecorder,
            CurrentUserProvider currentUserProvider,
            EquipmentStatusHistoryRepository equipmentStatusHistoryRepository,
            EquipmentMovementHistoryRepository equipmentMovementHistoryRepository,
            EquipmentAssignmentHistoryRepository equipmentAssignmentHistoryRepository) {

        this.equipmentRepository = equipmentRepository;
        this.equipmentMapper = equipmentMapper;
        this.maintenanceRecordRepository = maintenanceRecordRepository;
        this.entityLookup = entityLookup;
        this.equipmentHistoryRecorder = equipmentHistoryRecorder;
        this.currentUserProvider = currentUserProvider;
        this.equipmentStatusHistoryRepository = equipmentStatusHistoryRepository;
        this.equipmentMovementHistoryRepository = equipmentMovementHistoryRepository;
        this.equipmentAssignmentHistoryRepository = equipmentAssignmentHistoryRepository;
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

    public PageResponse<EquipmentListResponse> searchEquipment(
            EquipmentSearchRequest request) {

        // 1. Initialize specification
        Specification<Equipment> specification =
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.conjunction();

        // 2. Combine optional filters
        if (request.getKeyword() != null
                && !request.getKeyword().isBlank()) {
            specification = specification.and(
                    EquipmentSpecification.hasKeyword(request.getKeyword()));
        }

        if (request.getDepartmentId() != null) {
            specification = specification.and(
                    EquipmentSpecification.hasDepartment(request.getDepartmentId()));
        }

        if (request.getType() != null) {
            specification = specification.and(
                    EquipmentSpecification.hasType(request.getType()));
        }

        if (request.getCategory() != null) {
            specification = specification.and(
                    EquipmentSpecification.hasCategory(request.getCategory()));
        }

        if (request.getMobile() != null) {
            specification = specification.and(
                    EquipmentSpecification.isMobile(request.getMobile()));
        }

        if (request.getCurrentRoomId() != null) {
            specification = specification.and(
                    EquipmentSpecification.hasCurrentRoom(request.getCurrentRoomId()));
        }

        if (request.getAssignedPersonId() != null) {
            specification = specification.and(
                    EquipmentSpecification.hasAssignedPerson(request.getAssignedPersonId()));
        }

        if (request.getUsageStatus() != null) {
            specification = specification.and(
                    EquipmentSpecification.hasUsageStatus(request.getUsageStatus()));
        }

        if (request.getCleaningStatus() != null) {
            specification = specification.and(
                    EquipmentSpecification.hasCleaningStatus(request.getCleaningStatus()));
        }

        if (request.getRepairStatus() != null) {
            specification = specification.and(
                    EquipmentSpecification.hasRepairStatus(request.getRepairStatus()));
        }

        if (request.getAvailability() != null) {
            specification = specification.and(
                    EquipmentSpecification.hasAvailability(request.getAvailability()));
        }

        // 3. Build sorting
        Sort sort = buildEquipmentSort(
                request.getSortBy(),
                request.getSortDir());

        // 4. Build pageable
        Pageable pageable = PageRequest.of(
                request.getPage(),
                request.getSize(),
                sort);

        // 5. Execute query
        Page<Equipment> equipmentPage =
                equipmentRepository.findAll(specification, pageable);

        // 6. Map entities to response DTOs
        List<EquipmentListResponse> responses = equipmentPage.getContent()
                .stream()
                .map(equipmentMapper::toResponse)
                .toList();

        // 7. Return PageResponse
        return new PageResponse<>(
                responses,
                equipmentPage.getNumber(),
                equipmentPage.getSize(),
                equipmentPage.getTotalElements(),
                equipmentPage.getTotalPages(),
                equipmentPage.isFirst(),
                equipmentPage.isLast()
        );
    }
    private Sort buildEquipmentSort(String sortBy, String sortDir) {

        Set<String> allowedSortFields = Set.of(
                "id",
                "name",
                "assetTag",
                "serialNumber",
                "type",
                "category",
                "mobile",
                "usageStatus",
                "cleaningStatus",
                "repairStatus"
        );

        if (sortBy == null || !allowedSortFields.contains(sortBy)) {
            throw new BadRequestException(
                    "Invalid sort field: " + sortBy);
        }

        Sort.Direction direction;

        if ("desc".equalsIgnoreCase(sortDir)) {
            direction = Sort.Direction.DESC;
        } else if ("asc".equalsIgnoreCase(sortDir)) {
            direction = Sort.Direction.ASC;
        } else {
            throw new BadRequestException(
                    "Invalid sort direction: " + sortDir);
        }

        return Sort.by(direction, sortBy)
                .and(Sort.by("id"));
    }

    @Transactional
    public EquipmentDetailResponse updateEquipment(Long id, UpdateEquipmentRequest request) {

        // 1. Find existing equipment
        Equipment equipment = entityLookup.getEquipmentOrThrow(id);

        // 2. Check duplicate asset tag
        if (equipmentRepository.existsByAssetTagAndIdNot(request.getAssetTag(), id)) {
            throw new DuplicateResourceException("Asset tag already exists: " + request.getAssetTag());
        }

        // 3. Check duplicate serial number
        if (equipmentRepository.existsBySerialNumberAndIdNot(request.getSerialNumber(), id)) {
            throw new DuplicateResourceException("Serial number already exists: " + request.getSerialNumber());
        }

        // 4. Update basic information
        equipment.setName(request.getName());
        equipment.setAssetTag(request.getAssetTag());
        equipment.setSerialNumber(request.getSerialNumber());
        equipment.setType(request.getType());
        equipment.setCategory(request.getCategory());

        // 5. Save equipment
        equipmentRepository.save(equipment);

        // 6. Return updated equipment details
        return getEquipmentById(id);
    }

    public EquipmentSummaryResponse getEquipmentSummary(){
        long total = equipmentRepository.count();

        long available = equipmentRepository.count(
                EquipmentSpecification.hasAvailability(EquipmentAvailability.AVAILABLE)
        );

        long inUse = equipmentRepository.count(
                EquipmentSpecification.hasAvailability(EquipmentAvailability.IN_USE)
        );

        long unavailable = equipmentRepository.count(
                EquipmentSpecification.hasAvailability(EquipmentAvailability.UNAVAILABLE)
        );

        return new EquipmentSummaryResponse(total, available, inUse, unavailable);
    }

    @Transactional
    public void deleteEquipment(Long id) {

        Equipment equipment = entityLookup.getEquipmentOrThrow(id);

        if (equipment.getUsageStatus() != UsageStatus.IDLE) {
            throw new BusinessRuleViolationException(
                    "Equipment must be idle before deletion.");
        }

        if (equipment.getRepairStatus() != RepairStatus.ACTIVE) {
            throw new BusinessRuleViolationException(
                    "Equipment under repair cannot be deleted.");
        }

        if (equipment.getAssignedPerson() != null) {
            throw new BusinessRuleViolationException(
                    "Assigned equipment cannot be deleted.");
        }

        if (equipmentStatusHistoryRepository.existsByEquipmentId(id)
                || equipmentMovementHistoryRepository.existsByEquipmentId(id)
                || equipmentAssignmentHistoryRepository.existsByEquipmentId(id)
                || maintenanceRecordRepository.existsByEquipmentId(id)) {

            throw new BusinessRuleViolationException(
                    "Equipment with historical records cannot be deleted.");
        }

        equipmentRepository.delete(equipment);
    }


}
