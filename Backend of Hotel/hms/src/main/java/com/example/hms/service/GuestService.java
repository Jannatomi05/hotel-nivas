package com.example.hms.service;

import com.example.hms.entity.Guest;
import com.example.hms.repository.GuestRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class GuestService {

    private final GuestRepository guestRepository;

    public GuestService(GuestRepository guestRepository) {
        this.guestRepository = guestRepository;
    }

    // 1. Create / Add New Guest
    public Guest saveGuest(Guest guest) {
        return guestRepository.save(guest);
    }

    // 2. Read / Get All Guests
    public List<Guest> getAllGuests() {
        return guestRepository.findAll();
    }

    // 3. Read / Get Guest by ID
    public Optional<Guest> getGuestById(Integer id) {
        return guestRepository.findById(id);
    }

    // 4. Update Guest
    public Guest updateGuest(Integer id, Guest updatedGuest) {
        return guestRepository.findById(id).map(guest -> {
            guest.setName(updatedGuest.getName());
            guest.setPhone(updatedGuest.getPhone());
            guest.setEmail(updatedGuest.getEmail());
            guest.setAddress(updatedGuest.getAddress());
            guest.setNationality(updatedGuest.getNationality());
            guest.setIdNumber(updatedGuest.getIdNumber());
            return guestRepository.save(guest);
        }).orElseThrow(() -> new RuntimeException("Guest not found with ID: " + id));
    }

    // 5. Delete Guest
    public void deleteGuest(Integer id) {
        guestRepository.deleteById(id);
    }
}