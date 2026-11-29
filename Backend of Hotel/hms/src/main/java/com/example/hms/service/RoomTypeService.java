package com.example.hms.service;

import com.example.hms.entity.RoomType;
import com.example.hms.repository.RoomTypeRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RoomTypeService {
    private final RoomTypeRepository roomTypeRepository;

    public RoomTypeService(RoomTypeRepository roomTypeRepository) {
        this.roomTypeRepository = roomTypeRepository;
    }

    public RoomType saveRoomType(RoomType roomType) {
        return roomTypeRepository.save(roomType);
    }

    public List<RoomType> getAllRoomTypes() {
        return roomTypeRepository.findAll();
    }

    public RoomType getRoomTypeById(Integer id) {
        return roomTypeRepository.findById(id).orElse(null);
    }

    public RoomType updateRoomType(Integer id, RoomType roomType) {
        RoomType existing = getRoomTypeById(id);
        if (existing == null) {
            return null;
        }
        existing.setTypeName(roomType.getTypeName());
        existing.setDescription(roomType.getDescription());
        existing.setCapacity(roomType.getCapacity());
        existing.setBasePrice(roomType.getBasePrice());
        return roomTypeRepository.save(existing);
    }

    public void deleteRoomType(Integer id) {
        roomTypeRepository.deleteById(id);
    }
}
