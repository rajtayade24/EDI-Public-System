package com.projects.complaintManagementSystem.dto.request;

import com.projects.complaintManagementSystem.enums.PriorityType;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SlaPolicyCreateRequest {

    @NotNull(message = "departmentId is required")
    private Long departmentId;

    @NotNull(message = "priority is required")
    private PriorityType priority;

    @NotNull(message = "dueHours is required")
    @Min(value = 1, message = "dueHours must be at least 1")
    @Max(value = 720, message = "dueHours must not exceed 720")
    private Integer dueHours;

    @NotNull(message = "escalationHours is required")
    @Min(value = 1, message = "escalationHours must be at least 1")
    @Max(value = 720, message = "escalationHours must not exceed 720")
    private Integer escalationHours;

    @Builder.Default
    private boolean active = true;

    @AssertTrue(message = "escalationHours must be less than or equal to dueHours")
    public boolean isEscalationWindowValid() {
        if (dueHours == null || escalationHours == null) {
            return true;
        }
        return escalationHours <= dueHours;
    }
}
