package com.qt.hospital_equipment_tracking.service;

import com.qt.hospital_equipment_tracking.dto.response.RoomResponse;
import com.qt.hospital_equipment_tracking.mapper.RoomMapper;
import com.qt.hospital_equipment_tracking.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class RoomService {

    private final RoomRepository roomRepository;
    private final RoomMapper roomMapper;

    public RoomService(RoomRepository roomRepository, RoomMapper roomMapper) {
        this.roomRepository = roomRepository;
        this.roomMapper = roomMapper;
    }

    public List<RoomResponse> getAllRooms() {
        return roomRepository.findAll()
                .stream()
                .map(roomMapper::toResponse)
                .toList();
    }

    public List<RoomResponse> getRoomsByDepartmentId(Long departmentId) {
        return roomRepository.findByDepartmentId(departmentId)
                .stream()
                .map(roomMapper::toResponse)
                .toList();
    }
}