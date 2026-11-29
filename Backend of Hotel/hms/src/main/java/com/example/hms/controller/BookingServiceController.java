package com.example.hms.controller;

import com.example.hms.entity.BookingService;
import com.example.hms.service.BookingServiceService;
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
@RequestMapping("/api/booking-services")
public class BookingServiceController {
    private final BookingServiceService bookingServiceService;

    public BookingServiceController(BookingServiceService bookingServiceService) {
        this.bookingServiceService = bookingServiceService;
    }

    @PostMapping
    public ResponseEntity<BookingService> createBookingService(@RequestBody BookingService bookingService) {
        return ResponseEntity.ok(bookingServiceService.saveBookingService(bookingService));
    }

    @GetMapping
    public List<BookingService> getAllBookingServices() {
        return bookingServiceService.getAllBookingServices();
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingService> getBookingServiceById(@PathVariable Integer id) {
        BookingService bookingService = bookingServiceService.getBookingServiceById(id);
        if (bookingService == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(bookingService);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookingService> updateBookingService(@PathVariable Integer id, @RequestBody BookingService bookingService) {
        BookingService updated = bookingServiceService.updateBookingService(id, bookingService);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBookingService(@PathVariable Integer id) {
        bookingServiceService.deleteBookingService(id);
        return ResponseEntity.noContent().build();
    }
}
