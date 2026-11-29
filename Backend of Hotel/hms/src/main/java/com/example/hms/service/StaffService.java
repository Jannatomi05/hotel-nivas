package com.example.hms.service;

import com.example.hms.entity.Staff;
import com.example.hms.repository.StaffRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class StaffService {
    private final StaffRepository staffRepository;

    public StaffService(StaffRepository staffRepository) {
        this.staffRepository = staffRepository;
    }

    public Staff saveStaff(Staff staff) {
        return staffRepository.save(staff);
    }

    public List<Staff> getAllStaff() {
        return staffRepository.findAll();
    }

    public Staff getStaffById(Integer id) {
        return staffRepository.findById(id).orElse(null);
    }

    public Staff updateStaff(Integer id, Staff staff) {
        Staff existing = getStaffById(id);
        if (existing == null) {
            return null;
        }
        existing.setName(staff.getName());
        existing.setPhone(staff.getPhone());
        existing.setEmail(staff.getEmail());
        existing.setUsername(staff.getUsername());
        existing.setPassword(staff.getPassword());
        existing.setRoleId(staff.getRoleId());
        existing.setSalary(staff.getSalary());
        existing.setJoinDate(staff.getJoinDate());
        existing.setShift(staff.getShift());
        return staffRepository.save(existing);
    }

    public void deleteStaff(Integer id) {
        staffRepository.deleteById(id);
    }
}
