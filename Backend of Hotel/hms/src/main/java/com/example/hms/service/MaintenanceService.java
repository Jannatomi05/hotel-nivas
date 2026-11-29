package com.example.hms.service;

import com.example.hms.entity.Maintenance;
import com.example.hms.repository.MaintenanceRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MaintenanceService {
    private final MaintenanceRepository maintenanceRepository;

    public MaintenanceService(MaintenanceRepository maintenanceRepository) {
        this.maintenanceRepository = maintenanceRepository;
    }

    public Maintenance saveMaintenance(Maintenance maintenance) {
        return maintenanceRepository.save(maintenance);
    }

    public List<Maintenance> getAllMaintenance() {
        return maintenanceRepository.findAll();
    }

    public Maintenance getMaintenanceById(Integer id) {
        return maintenanceRepository.findById(id).orElse(null);
    }

    public Maintenance updateMaintenance(Integer id, Maintenance maintenance) {
        Maintenance existing = getMaintenanceById(id);
        if (existing == null) {
            return null;
        }
        existing.setRoomId(maintenance.getRoomId());
        existing.setReportedBy(maintenance.getReportedBy());
        existing.setIssueDescription(maintenance.getIssueDescription());
        existing.setReportedDate(maintenance.getReportedDate());
        existing.setStatus(maintenance.getStatus());
        existing.setResolvedDate(maintenance.getResolvedDate());
        return maintenanceRepository.save(existing);
    }

    public void deleteMaintenance(Integer id) {
        maintenanceRepository.deleteById(id);
    }
}
