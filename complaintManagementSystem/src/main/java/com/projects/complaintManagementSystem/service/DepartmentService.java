package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.dto.request.DepartmentRequestDto;
import com.projects.complaintManagementSystem.dto.response.department.DepartmentResponseDto;

import java.util.List;

public interface DepartmentService {

    DepartmentResponseDto createDepartment(DepartmentRequestDto request);

    DepartmentResponseDto updateDepartment(Long id, DepartmentRequestDto request);

    DepartmentResponseDto getDepartmentById(Long id);

    List<DepartmentResponseDto> getAllDepartments();

    void deleteDepartment(Long id);
}