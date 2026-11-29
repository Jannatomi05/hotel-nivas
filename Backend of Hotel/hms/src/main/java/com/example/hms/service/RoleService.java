package com.example.hms.service;

import com.example.hms.entity.Role;
import com.example.hms.repository.RoleRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RoleService {
    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public Role saveRole(Role role) {
        return roleRepository.save(role);
    }

    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    public Role getRoleById(Integer id) {
        return roleRepository.findById(id).orElse(null);
    }

    public Role updateRole(Integer id, Role role) {
        Role existing = getRoleById(id);
        if (existing == null) {
            return null;
        }
        existing.setRoleName(role.getRoleName());
        existing.setDescription(role.getDescription());
        return roleRepository.save(existing);
    }

    public void deleteRole(Integer id) {
        roleRepository.deleteById(id);
    }
}

