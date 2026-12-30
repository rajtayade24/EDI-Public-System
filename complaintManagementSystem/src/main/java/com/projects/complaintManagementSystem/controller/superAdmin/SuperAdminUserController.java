package com.projects.complaintManagementSystem.controller.superAdmin;


import com.projects.complaintManagementSystem.dto.request.AccountStatusUpdateRequest;
import com.projects.complaintManagementSystem.dto.response.user.UserDto;
import com.projects.complaintManagementSystem.service.UserService;
import com.projects.complaintManagementSystem.util.PageableSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/super-admin/users")
@Tag(name = "Super Admin", description = "Global user directory and account status administration")
@SecurityRequirement(name = "bearerAuth")
public class SuperAdminUserController {

    private final UserService userService;

    @Operation(summary = "List platform users", description = "Role: SUPER_ADMIN or DEPARTMENT_ADMIN.")
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','DEPARTMENT_ADMIN')")
    public ResponseEntity<Page<UserDto>> getUsers(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active,

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,

            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Pageable pageable = PageableSupport.createPageable(
                page, size, sortBy, sortDir, PageableSupport.USER_SORT_FIELDS, "createdAt"
        );

        return ResponseEntity.ok(
                userService.getUsers(search, active, pageable)
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','DEPARTMENT_ADMIN')")
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping("/count")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Long> countUsers() {
        return ResponseEntity.ok(userService.getUserCount());
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<UserDto> updateUserStatus(
            @PathVariable Long id,
            @Valid @RequestBody AccountStatusUpdateRequest request
    ) {
        return ResponseEntity.ok(userService.updateUserAccountStatus(id, request));
    }
}
