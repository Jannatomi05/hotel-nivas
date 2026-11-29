package com.example.hms.controller;

import com.example.hms.entity.HousekeepingTask;
import com.example.hms.service.HousekeepingTaskService;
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
@RequestMapping("/api/housekeeping-tasks")
public class HousekeepingTaskController {
    private final HousekeepingTaskService housekeepingTaskService;

    public HousekeepingTaskController(HousekeepingTaskService housekeepingTaskService) {
        this.housekeepingTaskService = housekeepingTaskService;
    }

    @PostMapping
    public ResponseEntity<HousekeepingTask> createHousekeepingTask(@RequestBody HousekeepingTask task) {
        return ResponseEntity.ok(housekeepingTaskService.saveHousekeepingTask(task));
    }

    @GetMapping
    public List<HousekeepingTask> getAllHousekeepingTasks() {
        return housekeepingTaskService.getAllHousekeepingTasks();
    }

    @GetMapping("/{id}")
    public ResponseEntity<HousekeepingTask> getHousekeepingTaskById(@PathVariable Integer id) {
        HousekeepingTask task = housekeepingTaskService.getHousekeepingTaskById(id);
        if (task == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(task);
    }

    @PutMapping("/{id}")
    public ResponseEntity<HousekeepingTask> updateHousekeepingTask(@PathVariable Integer id, @RequestBody HousekeepingTask task) {
        HousekeepingTask updated = housekeepingTaskService.updateHousekeepingTask(id, task);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHousekeepingTask(@PathVariable Integer id) {
        housekeepingTaskService.deleteHousekeepingTask(id);
        return ResponseEntity.noContent().build();
    }
}

