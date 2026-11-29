package com.example.hms.service;

import com.example.hms.entity.Booking;
import com.example.hms.entity.Maintenance;
import com.example.hms.entity.Payment;
import com.example.hms.repository.BookingRepository;
import com.example.hms.repository.BookingServiceRepository;
import com.example.hms.repository.MaintenanceRepository;
import com.example.hms.repository.PaymentRepository;
import com.example.hms.repository.RoomRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {
    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final PaymentRepository paymentRepository;
    private final BookingServiceRepository bookingServiceRepository;
    private final MaintenanceRepository maintenanceRepository;

    public ReportService(BookingRepository bookingRepository, RoomRepository roomRepository, PaymentRepository paymentRepository, BookingServiceRepository bookingServiceRepository, MaintenanceRepository maintenanceRepository) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.paymentRepository = paymentRepository;
        this.bookingServiceRepository = bookingServiceRepository;
        this.maintenanceRepository = maintenanceRepository;
    }

    public Map<String, Object> occupancyReport(LocalDate date) {
        long totalRooms = roomRepository.count();
        long occupied = 0;
        for (Booking booking : bookingRepository.findAll()) {
            if (!"CANCELLED".equals(booking.getStatus()) && !date.isBefore(booking.getCheckIn()) && date.isBefore(booking.getCheckOut())) {
                occupied++;
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("date", date.toString());
        result.put("totalRooms", totalRooms);
        result.put("occupiedRooms", occupied);
        result.put("occupancyPercent", totalRooms == 0 ? 0 : occupied * 100.0 / totalRooms);
        return result;
    }

    public List<Payment> paymentsReport(LocalDate date) {
        List<Payment> result = new ArrayList<>();
        for (Payment payment : paymentRepository.findAll()) {
            if (date.equals(payment.getPaymentDate())) {
                result.add(payment);
            }
        }
        return result;
    }

    public List<Map<String, Object>> outstandingReport() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Booking booking : bookingRepository.findAll()) {
            if ("CANCELLED".equals(booking.getStatus())) {
                continue;
            }
            long nights = ChronoUnit.DAYS.between(booking.getCheckIn(), booking.getCheckOut());
            double roomCharge = nights * (booking.getNightlyRate() == null ? 0 : booking.getNightlyRate());
            double serviceTotal = 0;
            for (com.example.hms.entity.BookingService item : bookingServiceRepository.findAll()) {
                if (booking.getBookingId().equals(item.getBookingId())) {
                    serviceTotal += (item.getQuantity() == null ? 0 : item.getQuantity()) * (item.getUnitPrice() == null ? 0 : item.getUnitPrice());
                }
            }
            double paid = 0;
            for (Payment payment : paymentRepository.findAll()) {
                if (booking.getBookingId().equals(payment.getBookingId())) {
                    paid += payment.getAmount() == null ? 0 : payment.getAmount();
                }
            }
            double total = roomCharge + serviceTotal;
            double outstanding = total - paid;
            if (outstanding > 0) {
                Map<String, Object> row = new HashMap<>();
                row.put("bookingId", booking.getBookingId());
                row.put("guestId", booking.getGuestId());
                row.put("roomId", booking.getRoomId());
                row.put("total", total);
                row.put("paid", paid);
                row.put("outstanding", outstanding);
                result.add(row);
            }
        }
        return result;
    }

    public List<Maintenance> maintenanceReport() {
        return maintenanceRepository.findAll();
    }
}
