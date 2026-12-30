package com.projects.complaintManagementSystem.controller.admin;

import com.projects.complaintManagementSystem.dto.request.AccountStatusUpdateRequest;
import com.projects.complaintManagementSystem.dto.request.CreateOfficerRequest;
import com.projects.complaintManagementSystem.dto.response.user.OfficerResponseDto;
import com.projects.complaintManagementSystem.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.projects.complaintManagementSystem.enums.AccountStatusType;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/officers")
@Tag(name = "Department Admin", description = "Department officer roster, creation, and account status management")
@SecurityRequirement(name = "bearerAuth")
public class AdminOfficersController {

    private final UserService userService;

    @Operation(summary = "List officers in current admin's department", description = "Role: DEPARTMENT_ADMIN or SUPER_ADMIN.")
    @GetMapping("/my-department")
    @PreAuthorize("hasAnyRole('DEPARTMENT_ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<Page<OfficerResponseDto>> getOfficersOfMyDepartment(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) AccountStatusType accountStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        return ResponseEntity.ok(
                userService.getOfficersOfCurrentAdminDepartment(search, accountStatus, page, size, sortBy, sortDir));
    }

    @GetMapping("/{officerId}")
    @PreAuthorize("hasAnyRole('DEPARTMENT_ADMIN','SUPER_ADMIN')")
    public ResponseEntity<OfficerResponseDto> getOfficerById(
            @PathVariable Long officerId) {

        return ResponseEntity.ok(
                userService.getOfficerById(officerId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DEPARTMENT_ADMIN','SUPER_ADMIN')")
    public ResponseEntity<OfficerResponseDto> createOfficer(
            @Valid @RequestBody CreateOfficerRequest request) {

        return ResponseEntity.ok(
                userService.createOfficer(request));
    }

    @PatchMapping("/{officerId}/status")
    @PreAuthorize("hasAnyRole('DEPARTMENT_ADMIN','SUPER_ADMIN')")
    public ResponseEntity<OfficerResponseDto> updateOfficerStatus(
            @PathVariable Long officerId,
            @Valid @RequestBody AccountStatusUpdateRequest request) {
        return ResponseEntity.ok(userService.updateOfficerAccountStatus(officerId, request));
    }


//    @PutMapping("/{officerId}")
//    @PreAuthorize("hasAnyRole('DEPARTMENT_ADMIN','SUPER_ADMIN')")
//    public ResponseEntity<OfficerResponseDto> updateOfficer(
//            @PathVariable Long officerId,
//            @RequestBody UpdateOfficerRequest request) {
//
//        return ResponseEntity.ok(
//                userService.updateOfficer(officerId, request));
//    }

//    @PatchMapping("/{officerId}/status")
//@PreAuthorize("hasAnyRole('DEPARTMENT_ADMIN','SUPER_ADMIN')")
//public ResponseEntity<?> updateOfficerStatus(
//        @PathVariable Long officerId,
//        @RequestParam AccountStatusType status) {
//
//    return ResponseEntity.ok(
//            userService.updateOfficerStatus(officerId, status));
//}

//    @DeleteMapping("/{officerId}")
//@PreAuthorize("hasRole('SUPER_ADMIN')")
//public ResponseEntity<?> deleteOfficer(
//        @PathVariable Long officerId) {
//
//    userService.deleteOfficer(officerId);
//    return ResponseEntity.ok("Officer deleted");
//}


//@GetMapping("/{officerId}/performance")
//@PreAuthorize("hasAnyRole('DEPARTMENT_ADMIN','SUPER_ADMIN')")
//public ResponseEntity<OfficerPerformanceDto> getOfficerPerformance(
//        @PathVariable Long officerId) {
//
//    return ResponseEntity.ok(
//            userService.getOfficerPerformance(officerId));
//}

    //@GetMapping("/{officerId}/workload")
    //@PreAuthorize("hasAnyRole('DEPARTMENT_ADMIN','SUPER_ADMIN')")
    //public ResponseEntity<OfficerWorkloadDto> getOfficerWorkload(
    //        @PathVariable Long officerId) {
    //
    //    return ResponseEntity.ok(
    //            userService.getOfficerWorkload(officerId));
    //}

//    @PatchMapping("/{officerId}/department")
//@PreAuthorize("hasRole('SUPER_ADMIN')")
//public ResponseEntity<?> transferOfficerDepartment(
//        @PathVariable Long officerId,
//        @RequestParam Long departmentId) {
//
//    return ResponseEntity.ok(
//            userService.transferOfficerDepartment(officerId, departmentId));
//}
}
