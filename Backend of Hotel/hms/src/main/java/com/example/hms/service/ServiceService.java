package com.example.hms.service;

import com.example.hms.entity.Service;
import com.example.hms.repository.ServiceRepository;
import java.util.List;

@org.springframework.stereotype.Service
public class ServiceService {
    private final ServiceRepository serviceRepository;

    public ServiceService(ServiceRepository serviceRepository) {
        this.serviceRepository = serviceRepository;
    }

    public Service saveService(Service service) {
        return serviceRepository.save(service);
    }

    public List<Service> getAllServices() {
        return serviceRepository.findAll();
    }

    public Service getServiceById(Integer id) {
        return serviceRepository.findById(id).orElse(null);
    }

    public Service updateService(Integer id, Service service) {
        Service existing = getServiceById(id);
        if (existing == null) {
            return null;
        }
        existing.setServiceName(service.getServiceName());
        existing.setUnitPrice(service.getUnitPrice());
        existing.setDescription(service.getDescription());
        existing.setIsActive(service.getIsActive());
        return serviceRepository.save(existing);
    }

    public void deleteService(Integer id) {
        serviceRepository.deleteById(id);
    }
}
