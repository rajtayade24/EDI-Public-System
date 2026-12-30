package com.projects.complaintManagementSystem.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplaintAssignmentRequestDto {

    @NotNull
    private Long complaintId;

    @NotNull
    private Long officerId;
}