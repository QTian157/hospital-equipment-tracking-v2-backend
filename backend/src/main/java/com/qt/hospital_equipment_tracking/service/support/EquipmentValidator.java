package com.qt.hospital_equipment_tracking.service.support;

import com.qt.hospital_equipment_tracking.exception.BusinessRuleViolationException;
import com.qt.hospital_equipment_tracking.model.Equipment;
import com.qt.hospital_equipment_tracking.model.enums.RepairStatus;
import com.qt.hospital_equipment_tracking.model.enums.UsageStatus;
import org.springframework.stereotype.Component;

@Component
public class EquipmentValidator {
    public void validateIdle(Equipment equipment) {

        if (equipment.getUsageStatus() != UsageStatus.IDLE) {
            throw new BusinessRuleViolationException("Equipment must be idle.");
        }
    }

    public void validateActive(Equipment equipment) {

        if (equipment.getRepairStatus() != RepairStatus.ACTIVE) {
            throw new BusinessRuleViolationException(
                    "Equipment must be active.");
        }
    }
}
