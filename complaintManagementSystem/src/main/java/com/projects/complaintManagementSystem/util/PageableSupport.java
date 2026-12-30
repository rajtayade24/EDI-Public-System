package com.projects.complaintManagementSystem.util;

import com.projects.complaintManagementSystem.exceptions.BadRequestException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Map;

/**
 * Centralized pagination bounds and allowlisted sort-field mappings across all API modules.
 */
public final class PageableSupport {

    public static final int MAX_PAGE_SIZE = 100;
    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int MIN_TREND_MONTHS = 1;
    public static final int MAX_TREND_MONTHS = 24;

    public static final Map<String, String> AUDIT_LOG_SORT_FIELDS = Map.of(
            "createdAt", "createdAt",
            "actionType", "actionType",
            "entityName", "entityName",
            "entityId", "entityId",
            "id", "id"
    );

    public static final Map<String, String> USER_SORT_FIELDS = Map.of(
            "createdAt", "createdAt",
            "updatedAt", "updatedAt",
            "firstName", "firstName",
            "lastName", "lastName",
            "email", "email",
            "mobile", "mobile",
            "role", "role",
            "accountStatusType", "accountStatusType",
            "id", "id"
    );

    public static final Map<String, String> OFFICER_SORT_FIELDS = Map.of(
            "createdAt", "createdAt",
            "updatedAt", "updatedAt",
            "firstName", "firstName",
            "lastName", "lastName",
            "accountStatusType", "accountStatusType",
            "name", "officerProfile.name",
            "employeeId", "officerProfile.employeeId",
            "lastLoginAt", "officerProfile.lastLoginAt",
            "id", "id"
    );

    public static final Map<String, String> ASSIGNMENT_SORT_FIELDS = Map.ofEntries(
            Map.entry("assignedAt", "assignedAt"),
            Map.entry("dueAt", "dueAt"),
            Map.entry("acceptedAt", "acceptedAt"),
            Map.entry("closedAt", "closedAt"),
            Map.entry("assignmentStatus", "assignmentStatus"),
            Map.entry("assignmentType", "assignmentType"),
            Map.entry("matchScore", "matchScore"),
            Map.entry("id", "id"),
            Map.entry("createdAt", "complaint.createdAt"),
            Map.entry("updatedAt", "complaint.updatedAt"),
            Map.entry("complaintId", "complaint.complaintId"),
            Map.entry("priority", "complaint.priority"),
            Map.entry("status", "complaint.status")
    );

    public static final Map<String, String> COMPLAINT_SORT_FIELDS = Map.of(
            "createdAt", "createdAt",
            "updatedAt", "updatedAt",
            "priority", "priority",
            "status", "status",
            "complaintId", "complaintId",
            "id", "id"
    );

    public static final Map<String, String> NOTIFICATION_SORT_FIELDS = Map.of(
            "createdAt", "createdAt",
            "readStatus", "readStatus",
            "type", "type",
            "id", "id"
    );

    public static final Map<String, String> SLA_POLICY_SORT_FIELDS = Map.of(
            "id", "id",
            "priority", "priority",
            "dueHours", "dueHours",
            "escalationHours", "escalationHours",
            "active", "active",
            "createdAt", "createdAt",
            "updatedAt", "updatedAt",
            "department", "department.name"
    );

    public static final Map<String, String> ESCALATION_SORT_FIELDS = Map.of(
            "createdAt", "createdAt",
            "level", "level",
            "id", "id",
            "complaintId", "complaint.complaintId",
            "complaintStatus", "complaint.status"
    );

    private PageableSupport() {
    }

    public static int clampPage(int page) {
        return Math.max(0, page);
    }

    public static int clampSize(int size) {
        if (size <= 0) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(size, MAX_PAGE_SIZE);
    }

    public static int clampMonths(int months) {
        if (months < MIN_TREND_MONTHS) {
            return MIN_TREND_MONTHS;
        }
        return Math.min(months, MAX_TREND_MONTHS);
    }

    public static Pageable createPageable(
            int page,
            int size,
            String sortBy,
            String sortDir,
            Map<String, String> allowedSortFields,
            String defaultSortField
    ) {
        String key = (sortBy == null || sortBy.isBlank()) ? defaultSortField : sortBy.trim();
        String mappedField = allowedSortFields.get(key);
        if (mappedField == null) {
            throw new BadRequestException("Unsupported sort field: " + key);
        }

        Sort.Direction direction;
        if (sortDir == null || sortDir.isBlank()) {
            direction = Sort.Direction.DESC;
        } else if ("asc".equalsIgnoreCase(sortDir.trim())) {
            direction = Sort.Direction.ASC;
        } else if ("desc".equalsIgnoreCase(sortDir.trim())) {
            direction = Sort.Direction.DESC;
        } else {
            throw new BadRequestException("Unsupported sort direction: " + sortDir);
        }

        return PageRequest.of(clampPage(page), clampSize(size), Sort.by(direction, mappedField));
    }
}
