package com.qt.hospital_equipment_tracking.repository;

import com.qt.hospital_equipment_tracking.model.MaintenanceRecord;
import com.qt.hospital_equipment_tracking.model.enums.MaintenanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MaintenanceRecordRepository extends JpaRepository<MaintenanceRecord, Long> {

    List<MaintenanceRecord> findByEquipmentIdOrderByCreatedAtDesc(Long equipmentId);

    boolean existsByEquipmentIdAndMaintenanceStatus(Long equipmentId, MaintenanceStatus maintenanceStatus);

    Optional<MaintenanceRecord>
    findFirstByEquipmentIdAndMaintenanceStatusAndScheduledAtAfterOrderByScheduledAtAsc(
            Long equipmentId,
            MaintenanceStatus maintenanceStatus,
            LocalDateTime scheduledAt);

    boolean existsByEquipmentId(Long id);

    long countByMaintenanceStatus(
            MaintenanceStatus maintenanceStatus);

    long countByMaintenanceStatusAndScheduledAtBefore(
            MaintenanceStatus maintenanceStatus,
            LocalDateTime scheduledAt);

    long countByMaintenanceStatusAndScheduledAtBetween(
            MaintenanceStatus maintenanceStatus,
            LocalDateTime start,
            LocalDateTime end);
}