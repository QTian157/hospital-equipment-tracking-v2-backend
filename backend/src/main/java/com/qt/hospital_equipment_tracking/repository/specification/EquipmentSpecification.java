package com.qt.hospital_equipment_tracking.repository.specification;

import com.qt.hospital_equipment_tracking.model.Equipment;
import com.qt.hospital_equipment_tracking.model.Room;
import com.qt.hospital_equipment_tracking.model.enums.*;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;

import java.util.Locale;

public class EquipmentSpecification {
    public static Specification<Equipment> hasDepartment(Long departmentId) {

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        root.get("department").get("id"),
                        departmentId
                );
    }
    public static Specification<Equipment> hasType(EquipmentType type) {

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        root.get("type"),
                        type
                );
    }

    public static Specification<Equipment> hasCategory(EquipmentCategory category) {

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        root.get("category"),
                        category
                );
    }
    public static Specification<Equipment> isMobile(Boolean mobile){

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("mobile"), mobile);
    }

    public static Specification<Equipment> hasUsageStatus(UsageStatus usageStatus){

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("usageStatus"), usageStatus);
    }

    public static Specification<Equipment> hasCleaningStatus(CleaningStatus cleaningStatus){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("cleaningStatus"), cleaningStatus);
    }

    public static Specification<Equipment> hasRepairStatus(RepairStatus repairStatus){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("repairStatus"), repairStatus);
    }

    public static Specification<Equipment> hasCurrentRoom(Long roomId){

        return (root, query, criteriaBuilder) ->
            criteriaBuilder.equal(root.get("currentRoom").get("id"), roomId);
    };

    public static Specification<Equipment> hasAssignedPerson(Long personId){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("assignedPerson").get("id"), personId);
    }

    public static Specification<Equipment> hasKeyword(String keyword){

        String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), pattern),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("assetTag")), pattern),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("serialNumber")), pattern)
                );
    }

    public static Specification<Equipment> hasAvailability(EquipmentAvailability availability) {

        return (root, query, criteriaBuilder) -> {

            Predicate ready = criteriaBuilder.and(
                    criteriaBuilder.equal(root.get("repairStatus"), RepairStatus.ACTIVE),
                    criteriaBuilder.or(
                            criteriaBuilder.equal(root.get("cleaningStatus"), CleaningStatus.CLEAN),
                            criteriaBuilder.equal(root.get("cleaningStatus"), CleaningStatus.NOT_REQUIRED)
                    )
            );

            return switch (availability) {
                case AVAILABLE -> criteriaBuilder.and(
                        ready,
                        criteriaBuilder.equal(
                                root.get("usageStatus"), UsageStatus.IDLE)
                );

                case IN_USE -> criteriaBuilder.and(
                        ready,
                        criteriaBuilder.equal(
                                root.get("usageStatus"), UsageStatus.IN_USE)
                );

                case UNAVAILABLE -> criteriaBuilder.not(ready);
            };
        };
    }
}
