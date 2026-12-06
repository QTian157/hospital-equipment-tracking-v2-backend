package com.qt.hospital_equipment_tracking.mapper;

import com.qt.hospital_equipment_tracking.dto.response.RecentActivityResponse;
import com.qt.hospital_equipment_tracking.model.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RecentActivityMapper {

    public RecentActivityResponse toResponse(EquipmentStatusHistory history) {

        Equipment equipment = history.getEquipment();

        List<String> changes = new ArrayList<>();

        if (history.getToUsageStatus() != null) {
            changes.add(history.getFromUsageStatus() + " → " + history.getToUsageStatus());
        }

        if (history.getToCleaningStatus() != null) {
            changes.add(history.getFromCleaningStatus() + " → " + history.getToCleaningStatus());
        }

        if (history.getToRepairStatus() != null) {
            changes.add(history.getFromRepairStatus() + " → " + history.getToRepairStatus());
        }

        String description = "";

        for (String change : changes) {

            if (!description.isEmpty()) {
                description += ", ";
            }

            description += change;
        }

        return new RecentActivityResponse(
                history.getId(),
                "STATUS",
                equipment.getId(),
                equipment.getName(),
                equipment.getAssetTag(),
                history.getAction().name(),
                description,
                getActorName(history.getChangedByUser()),
                history.getChangedAt()
        );
    }
    public RecentActivityResponse toResponse(EquipmentMovementHistory history) {

        Equipment equipment = history.getEquipment();

        Room fromRoom = history.getFromRoom();
        Room toRoom = history.getToRoom();

        String fromRoomName = fromRoom != null
                ? fromRoom.getName()
                : "No room";

        String toRoomName = toRoom.getName();

        String description = fromRoomName + " → " + toRoomName;

        return new RecentActivityResponse(
                history.getId(),
                "MOVEMENT",
                equipment.getId(),
                equipment.getName(),
                equipment.getAssetTag(),
                "MOVE",
                description,
                getActorName(history.getMovedByUser()),
                history.getMovedAt()
        );
    }

    public RecentActivityResponse toResponse(EquipmentAssignmentHistory history) {

        Equipment equipment = history.getEquipment();

        String fromPersonName = getPersonName(history.getFromPerson());
        String toPersonName = getPersonName(history.getToPerson());

        String description = fromPersonName + " → " + toPersonName;

        return new RecentActivityResponse(
                history.getId(),
                "ASSIGNMENT",
                equipment.getId(),
                equipment.getName(),
                equipment.getAssetTag(),
                history.getAction().name(),
                description,
                getActorName(history.getChangedByUser()),
                history.getChangedAt()
        );
    }
    private String getActorName(UserAccount userAccount) {

        Person person = userAccount.getPerson();

        return person != null
                ? person.getFirstName() + " " + person.getLastName()
                : userAccount.getUsername();
    }

    private String getPersonName(Person person) {

        return person != null
                ? person.getFirstName() + " " + person.getLastName()
                : "Unassigned";
    }
}
