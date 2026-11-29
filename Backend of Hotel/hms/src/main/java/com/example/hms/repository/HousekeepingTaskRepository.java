package com.example.hms.repository;

import com.example.hms.entity.HousekeepingTask;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HousekeepingTaskRepository extends JpaRepository<HousekeepingTask, Integer> {
}
