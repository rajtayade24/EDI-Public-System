package com.projects.complaintManagementSystem.controller.superAdmin;

import com.projects.complaintManagementSystem.entity.search.ComplaintSearchDocument;
import com.projects.complaintManagementSystem.service.search.ComplaintSearchService;
import com.projects.complaintManagementSystem.service.search.ComplaintSearchSyncService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/super-admin/complaints/search")
@Tag(name = "Super Admin", description = "Super Admin search index management")
@SecurityRequirement(name = "bearerAuth")
public class SuperAdminComplaintSearchController {

    private final ComplaintSearchService complaintSearchService;
    private final ComplaintSearchSyncService complaintSearchSyncService;

//    @GetMapping
//    @PreAuthorize("hasRole('SUPER_ADMIN')")
//    public ResponseEntity<Page<ComplaintSearchDocument>> searchComplaints(
//            @RequestParam(required = false) String keyword,
//            @RequestParam(required = false) String category,
//            @RequestParam(required = false) String status,
//            @RequestParam(required = false) String priority,
//            @RequestParam(required = false) String department,
//            @RequestParam(defaultValue = "0") int page,
//            @RequestParam(defaultValue = "10") int size,
//            @RequestParam(defaultValue = "createdAt") String sortBy,
//            @RequestParam(defaultValue = "desc") String sortDir
//    ) {
//        Sort sort = sortDir.equalsIgnoreCase("asc")
//                ? Sort.by(sortBy).ascending()
//                : Sort.by(sortBy).descending();
//
//        PageRequest pageable = PageRequest.of(page, size, sort);
//
//        return ResponseEntity.ok(
//                complaintSearchService.search(
//                        keyword, category, status, priority, department, pageable
//                )
//        );
//    }

    @PostMapping("/reindex")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<String> reindexAll() {
        complaintSearchSyncService.backfillAllComplaints();
        return ResponseEntity.ok("Elasticsearch reindex completed successfully");
    }
}