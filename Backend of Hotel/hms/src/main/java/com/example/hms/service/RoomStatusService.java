package com.example.hms.service;

import com.example.hms.entity.RoomStatus;
import com.example.hms.repository.RoomStatusRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RoomStatusService {
    private final RoomStatusRepository roomStatusRepository;

    public RoomStatusService(RoomStatusRepository roomStatusRepository) {
        this.roomStatusRepository = roomStatusRepository;
    }

    public RoomStatus saveRoomStatus(RoomStatus roomStatus) {
        return roomStatusRepository.save(roomStatus);
    }

    public List<RoomStatus> getAllRoomStatuses() {
        return roomStatusRepository.findAll();
    }

    public RoomStatus getRoomStatusById(Integer id) {
        return roomStatusRepository.findById(id).orElse(null);
    }

    public RoomStatus updateRoomStatus(Integer id, RoomStatus roomStatus) {
        RoomStatus existing = getRoomStatusById(id);
        if (existing == null) {
            return null;
        }
        existing.setStatusName(roomStatus.getStatusName());
        existing.setDescription(roomStatus.getDescription());
        return roomStatusRepository.save(existing);
    }

    public void deleteRoomStatus(Integer id) {
        roomStatusRepository.deleteById(id);
    }
}
