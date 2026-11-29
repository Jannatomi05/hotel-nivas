package com.example.hms.repository;

import com.example.hms.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Integer> {
    List<Booking> findByRoomIdAndStatusNot(Integer roomId, String status);
}
