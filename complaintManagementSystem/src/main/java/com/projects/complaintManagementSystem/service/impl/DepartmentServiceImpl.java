package com.projects.complaintManagementSystem.service.impl;

import com.projects.complaintManagementSystem.dto.request.DepartmentRequestDto;
import com.projects.complaintManagementSystem.dto.response.department.DepartmentResponseDto;
import com.projects.complaintManagementSystem.entity.Department;
import com.projects.complaintManagementSystem.enums.ActionType;
import com.projects.complaintManagementSystem.enums.EntityNameType;
import com.projects.complaintManagementSystem.exceptions.ResourceNotFoundException;
import com.projects.complaintManagementSystem.repository.DepartmentRepository;
import com.projects.complaintManagementSystem.service.AuditLogService;
import com.projects.complaintManagementSystem.service.DepartmentService;
import com.projects.complaintManagementSystem.service.UserService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final ModelMapper modelMapper;
    private final UserService userService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public DepartmentResponseDto createDepartment(DepartmentRequestDto request) {
        String name = request.getName().trim();

        if (departmentRepository.existsByNameIgnoreCase(name)) {
            throw new ResourceNotFoundException("Department already exists with name: " + name);
        }

        Department department = Department.builder()
                .name(name)
                .description(request.getDescription())
                .build();

        Department saved = departmentRepository.save(department);

        auditLogService.logAudit(
                userService.getCurrentUser(),
                ActionType.CREATE,
                EntityNameType.DEPARTMENT,
                department.getId(),
                null,
                department.getName(),
                "Department created"
        );
        return modelMapper.map(saved, DepartmentResponseDto.class);
    }

    @Override
    @Transactional
    public DepartmentResponseDto updateDepartment(Long id, DepartmentRequestDto request) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        String newName = request.getName().trim();

        if (!department.getName().equalsIgnoreCase(newName)
                && departmentRepository.existsByNameIgnoreCase(newName)) {
            throw new ResourceNotFoundException("Department already exists with name: " + newName);
        }

        String oldName = department.getName();

        department.setName(newName);
        department.setDescription(request.getDescription());

        Department updated = departmentRepository.save(department);

        auditLogService.logAudit(
                userService.getCurrentUser(),
                ActionType.UPDATE,
                EntityNameType.DEPARTMENT,
                department.getId(),
                oldName,
                department.getName(),
                "Department updated"
        );

        return modelMapper.map(updated, DepartmentResponseDto.class);
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentResponseDto getDepartmentById(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        return modelMapper.map(department, DepartmentResponseDto.class);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponseDto> getAllDepartments() {
        return departmentRepository.findAll()
                .stream()
                .map(dept -> modelMapper.map(dept, DepartmentResponseDto.class))
                .toList();
    }

    @Override
    @Transactional
    public void deleteDepartment(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        auditLogService.logAudit(
                userService.getCurrentUser(),
                ActionType.DELETE,
                EntityNameType.DEPARTMENT,
                department.getId(),
                null,
                department.getName(),
                "Department deleted"
        );

        departmentRepository.delete(department);
    }
}