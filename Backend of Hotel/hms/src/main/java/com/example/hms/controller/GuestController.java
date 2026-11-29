package com.example.hms.controller;

import com.example.hms.entity.Guest;
import com.example.hms.service.GuestService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/guests")
public class GuestController {

    private final GuestService guestService;

    public GuestController(GuestService guestService) {
        this.guestService = guestService;
    }

    // CREATE: POST http://localhost:8080/api/guests
    @PostMapping
    public ResponseEntity<Guest> createGuest(@RequestBody Guest guest) {
        return ResponseEntity.ok(guestService.saveGuest(guest));
    }

    // READ ALL: GET http://localhost:8080/api/guests
    @GetMapping
    public List<Guest> getAllGuests() {
        return guestService.getAllGuests();
    }

    // READ ONE: GET http://localhost:8080/api/guests/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Guest> getGuestById(@PathVariable Integer id) {
        return guestService.getGuestById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // UPDATE: PUT http://localhost:8080/api/guests/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Guest> updateGuest(@PathVariable Integer id, @RequestBody Guest guest) {
        return ResponseEntity.ok(guestService.updateGuest(id, guest));
    }

    // DELETE: DELETE http://localhost:8080/api/guests/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteGuest(@PathVariable Integer id) {
        guestService.deleteGuest(id);
        return ResponseEntity.ok("Guest deleted successfully!");
    }
}