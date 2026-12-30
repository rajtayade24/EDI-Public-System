package com.projects.complaintManagementSystem.config;

import com.projects.complaintManagementSystem.entity.Department;
import com.projects.complaintManagementSystem.repository.DepartmentRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DepartmentSeeder {

    private final DepartmentRepository departmentRepository;

    @PostConstruct
    public void seedDepartments() {

        saveIfNotExists("Water", "Handles water supply, leakage, pipelines, and drainage overflow issues");
        saveIfNotExists("Roads", "Responsible for roads, potholes, bridges, and infrastructure repairs");
        saveIfNotExists("Electricity", "Manages power supply, outages, transformers, and street lights");
        saveIfNotExists("Sanitation", "Handles garbage collection, waste management, and cleanliness");
        saveIfNotExists("Health", "Covers hospitals, ambulance services, and public health issues");
        saveIfNotExists("Education", "Responsible for schools, colleges, and educational services");
        saveIfNotExists("Administration", "Handles government services, corruption complaints, and approvals");
        saveIfNotExists("Other", "General complaints that do not fall into specific categories");
    }

    private void saveIfNotExists(String name, String description) {
        departmentRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> departmentRepository.save(
                        Department.builder()
                                .name(name)
                                .description(description)
                                .build()
                ));
    }
}