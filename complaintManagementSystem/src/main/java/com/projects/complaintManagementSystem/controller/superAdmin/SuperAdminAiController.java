package com.projects.complaintManagementSystem.controller.superAdmin;

import com.projects.complaintManagementSystem.dto.response.complaint.ai.AiRetrainJobResponse;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.ActionType;
import com.projects.complaintManagementSystem.enums.EntityNameType;
import com.projects.complaintManagementSystem.service.AuditLogService;
import com.projects.complaintManagementSystem.service.PythonAiService;
import com.projects.complaintManagementSystem.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/super-admin/ai")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
@Tag(name = "Super Admin", description = "AI model retraining job dispatch and status monitoring")
@SecurityRequirement(name = "bearerAuth")
public class SuperAdminAiController {

    private final PythonAiService pythonAiService;
    private final AuditLogService auditLogService;
    private final UserService userService;

    @Operation(summary = "Trigger asynchronous AI model retraining", description = "Role: SUPER_ADMIN.")
    @PostMapping("/retrain")
    public ResponseEntity<AiRetrainJobResponse> triggerRetrain() {
        User currentUser = userService.getCurrentUser();
        AiRetrainJobResponse job = pythonAiService.triggerRetrainJob();
        auditLogService.logAudit(
                currentUser,
                ActionType.UPDATE,
                EntityNameType.AI_ANALYSIS,
                0L,
                null,
                job != null ? job.getJobId() : "QUEUED",
                "Super Admin triggered asynchronous AI model retraining"
        );
        return ResponseEntity.accepted().body(job);
    }

    @GetMapping("/retrain/{jobId}")
    public ResponseEntity<AiRetrainJobResponse> getRetrainStatus(@PathVariable String jobId) {
        return ResponseEntity.ok(pythonAiService.getRetrainJobStatus(jobId));
    }
}
