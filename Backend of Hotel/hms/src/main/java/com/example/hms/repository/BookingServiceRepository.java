package com.example.hms.repository;

import com.example.hms.entity.BookingService;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingServiceRepository extends JpaRepository<BookingService, Integer> {
}
