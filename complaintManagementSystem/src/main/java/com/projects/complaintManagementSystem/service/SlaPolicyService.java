package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.dto.request.SlaPolicyCreateRequest;
import com.projects.complaintManagementSystem.dto.request.SlaPolicyUpdateRequest;
import com.projects.complaintManagementSystem.dto.response.common.PagedResponse;
import com.projects.complaintManagementSystem.dto.response.department.SlaPolicyResponseDto;
import com.projects.complaintManagementSystem.enums.PriorityType;

public interface SlaPolicyService {

    PagedResponse<SlaPolicyResponseDto> getSlaPolicies(
            Long departmentId,
            PriorityType priority,
            Boolean active,
            int page,
            int size,
            String sortBy,
            String sortDir
    );

    SlaPolicyResponseDto createSlaPolicy(SlaPolicyCreateRequest request);

    SlaPolicyResponseDto updateSlaPolicy(Long id, SlaPolicyUpdateRequest request);
}
