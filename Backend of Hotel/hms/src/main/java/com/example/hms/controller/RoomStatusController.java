package com.example.hms.controller;

import com.example.hms.entity.RoomStatus;
import com.example.hms.service.RoomStatusService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/room-statuses")
public class RoomStatusController {
    private final RoomStatusService roomStatusService;

    public RoomStatusController(RoomStatusService roomStatusService) {
        this.roomStatusService = roomStatusService;
    }

    @PostMapping
    public ResponseEntity<RoomStatus> createRoomStatus(@RequestBody RoomStatus roomStatus) {
        return ResponseEntity.ok(roomStatusService.saveRoomStatus(roomStatus));
    }

    @GetMapping
    public List<RoomStatus> getAllRoomStatuses() {
        return roomStatusService.getAllRoomStatuses();
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoomStatus> getRoomStatusById(@PathVariable Integer id) {
        RoomStatus roomStatus = roomStatusService.getRoomStatusById(id);
        if (roomStatus == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(roomStatus);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RoomStatus> updateRoomStatus(@PathVariable Integer id, @RequestBody RoomStatus roomStatus) {
        RoomStatus updated = roomStatusService.updateRoomStatus(id, roomStatus);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRoomStatus(@PathVariable Integer id) {
        roomStatusService.deleteRoomStatus(id);
        return ResponseEntity.noContent().build();
    }
}
