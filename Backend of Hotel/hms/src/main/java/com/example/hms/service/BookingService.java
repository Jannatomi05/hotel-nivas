package com.example.hms.service;

import com.example.hms.entity.Booking;
import com.example.hms.repository.BookingRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BookingService {
    private final BookingRepository bookingRepository;

    public BookingService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    private void checkOverlap(Booking booking, Integer ignoreId) {
        List<Booking> others = bookingRepository.findByRoomIdAndStatusNot(booking.getRoomId(), "CANCELLED");
        for (Booking other : others) {
            if (ignoreId != null && other.getBookingId().equals(ignoreId)) {
                continue;
            }
            if (booking.getCheckIn().isBefore(other.getCheckOut()) && booking.getCheckOut().isAfter(other.getCheckIn())) {
                throw new IllegalArgumentException("Room already booked for these dates");
            }
        }
    }

    public Booking saveBooking(Booking booking) {
        checkOverlap(booking, null);
        return bookingRepository.save(booking);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Booking getBookingById(Integer id) {
        return bookingRepository.findById(id).orElse(null);
    }

    public Booking updateBooking(Integer id, Booking booking) {
        Booking existing = getBookingById(id);
        if (existing == null) {
            return null;
        }
        checkOverlap(booking, id);
        existing.setGuestId(booking.getGuestId());
        existing.setRoomId(booking.getRoomId());
        existing.setStaffId(booking.getStaffId());
        existing.setCheckIn(booking.getCheckIn());
        existing.setCheckOut(booking.getCheckOut());
        existing.setNightlyRate(booking.getNightlyRate());
        existing.setStatus(booking.getStatus());
        existing.setNotes(booking.getNotes());
        return bookingRepository.save(existing);
    }

    public void deleteBooking(Integer id) {
        bookingRepository.deleteById(id);
    }
}
