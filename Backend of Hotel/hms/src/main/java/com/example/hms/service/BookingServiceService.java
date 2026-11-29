package com.example.hms.service;

import com.example.hms.entity.BookingService;
import com.example.hms.repository.BookingServiceRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BookingServiceService {
    private final BookingServiceRepository bookingServiceRepository;

    public BookingServiceService(BookingServiceRepository bookingServiceRepository) {
        this.bookingServiceRepository = bookingServiceRepository;
    }

    public BookingService saveBookingService(BookingService bookingService) {
        return bookingServiceRepository.save(bookingService);
    }

    public List<BookingService> getAllBookingServices() {
        return bookingServiceRepository.findAll();
    }

    public BookingService getBookingServiceById(Integer id) {
        return bookingServiceRepository.findById(id).orElse(null);
    }

    public BookingService updateBookingService(Integer id, BookingService bookingService) {
        BookingService existing = getBookingServiceById(id);
        if (existing == null) {
            return null;
        }
        existing.setBookingId(bookingService.getBookingId());
        existing.setServiceId(bookingService.getServiceId());
        existing.setQuantity(bookingService.getQuantity());
        existing.setUnitPrice(bookingService.getUnitPrice());
        existing.setServiceDate(bookingService.getServiceDate());
        return bookingServiceRepository.save(existing);
    }

    public void deleteBookingService(Integer id) {
        bookingServiceRepository.deleteById(id);
    }
}
