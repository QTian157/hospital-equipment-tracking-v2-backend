package com.qt.hospital_equipment_tracking.controller;

import com.qt.hospital_equipment_tracking.dto.response.RoomResponse;
import com.qt.hospital_equipment_tracking.service.RoomService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping
    public ResponseEntity<List<RoomResponse>> getRooms(@RequestParam(required = false) Long departmentId) {

        if (departmentId != null) {
            return ResponseEntity.ok(roomService.getRoomsByDepartmentId(departmentId));
        }

        return ResponseEntity.ok(roomService.getAllRooms());
    }
}