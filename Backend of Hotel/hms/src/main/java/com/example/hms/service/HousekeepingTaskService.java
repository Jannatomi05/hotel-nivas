package com.example.hms.service;

import com.example.hms.entity.HousekeepingTask;
import com.example.hms.repository.HousekeepingTaskRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class HousekeepingTaskService {
    private final HousekeepingTaskRepository housekeepingTaskRepository;

    public HousekeepingTaskService(HousekeepingTaskRepository housekeepingTaskRepository) {
        this.housekeepingTaskRepository = housekeepingTaskRepository;
    }

    public HousekeepingTask saveHousekeepingTask(HousekeepingTask task) {
        return housekeepingTaskRepository.save(task);
    }

    public List<HousekeepingTask> getAllHousekeepingTasks() {
        return housekeepingTaskRepository.findAll();
    }

    public HousekeepingTask getHousekeepingTaskById(Integer id) {
        return housekeepingTaskRepository.findById(id).orElse(null);
    }

    public HousekeepingTask updateHousekeepingTask(Integer id, HousekeepingTask task) {
        HousekeepingTask existing = getHousekeepingTaskById(id);
        if (existing == null) {
            return null;
        }
        existing.setRoomId(task.getRoomId());
        existing.setStaffId(task.getStaffId());
        existing.setTaskDate(task.getTaskDate());
        existing.setStatus(task.getStatus());
        existing.setRemarks(task.getRemarks());
        return housekeepingTaskRepository.save(existing);
    }

    public void deleteHousekeepingTask(Integer id) {
        housekeepingTaskRepository.deleteById(id);
    }
}
