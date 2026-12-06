package com.qt.hospital_equipment_tracking.service.support;

import com.qt.hospital_equipment_tracking.exception.BusinessRuleViolationException;
import com.qt.hospital_equipment_tracking.exception.ResourceNotFoundException;
import com.qt.hospital_equipment_tracking.model.*;
import com.qt.hospital_equipment_tracking.repository.*;
import org.springframework.stereotype.Component;

@Component
public class EntityLookup {
    private final EquipmentRepository equipmentRepository;
    private final PersonRepository personRepository;
    private final DepartmentRepository departmentRepository;
    private final RoomRepository roomRepository;
    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final UserAccountRepository userAccountRepository;


    public EntityLookup(EquipmentRepository equipmentRepository, PersonRepository personRepository, DepartmentRepository departmentRepository, RoomRepository roomRepository, MaintenanceRecordRepository maintenanceRecordRepository, UserAccountRepository userAccountRepository) {
        this.equipmentRepository = equipmentRepository;
        this.personRepository = personRepository;
        this.departmentRepository = departmentRepository;
        this.roomRepository = roomRepository;
        this.maintenanceRecordRepository = maintenanceRecordRepository;
        this.userAccountRepository = userAccountRepository;
    }

    public Equipment getEquipmentOrThrow(Long id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment not found with id: " + id));
    }

    public Person getPersonOrThrow(Long id) {
        return personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Person not found with id: " + id));
    }

    public Person getActivePersonOrThrow(Long id) {
        Person person = getPersonOrThrow(id);

        if (!Boolean.TRUE.equals(person.getActive())) {
            throw new BusinessRuleViolationException("Person is not active: " + id);
        }
        return person;
    }

    public Department getDepartmentOrThrow(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
    }

    public Room getRoomOrThrow(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));
    }
    public MaintenanceRecord getMaintenanceRecordOrThrow(Long id) {
        return maintenanceRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance record not found with id: " + id));
    }

    public UserAccount getUserAccount(String username) {
        return userAccountRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found with username: " + username));
    }
}
