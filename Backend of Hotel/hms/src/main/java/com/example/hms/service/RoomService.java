package com.example.hms.service;

import com.example.hms.entity.Room;
import com.example.hms.repository.RoomRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RoomService {
    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    public Room saveRoom(Room room) {
        return roomRepository.save(room);
    }

    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    public Room getRoomById(Integer id) {
        return roomRepository.findById(id).orElse(null);
    }

    public Room updateRoom(Integer id, Room room) {
        Room existing = getRoomById(id);
        if (existing == null) {
            return null;
        }
        existing.setRoomNumber(room.getRoomNumber());
        existing.setFloorNo(room.getFloorNo());
        existing.setRoomTypeId(room.getRoomTypeId());
        existing.setStatusId(room.getStatusId());
        return roomRepository.save(existing);
    }

    public void deleteRoom(Integer id) {
        roomRepository.deleteById(id);
    }
}
