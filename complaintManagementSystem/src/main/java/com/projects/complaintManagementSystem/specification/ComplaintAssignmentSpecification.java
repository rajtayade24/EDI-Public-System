package com.projects.complaintManagementSystem.specification;

import com.projects.complaintManagementSystem.entity.ComplaintAssignment;
import com.projects.complaintManagementSystem.entity.Complaint;
import com.projects.complaintManagementSystem.enums.AssignmentStatusType;
import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.enums.PriorityType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;

public class ComplaintAssignmentSpecification {

    // Only current officer
    public static Specification<ComplaintAssignment> assignedToOfficer(Long officerId) {
        return (root, query, cb) ->
                cb.equal(root.get("officer").get("id"), officerId);
    }

    // Only active assignment (VERY IMPORTANT)
    public static Specification<ComplaintAssignment> activeOnly() {
        return (root, query, cb) ->
                cb.isTrue(root.get("active"));
    }

    // Search across complaint fields
    public static Specification<ComplaintAssignment> search(String search) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(search)) return null;

            String like = "%" + search.toLowerCase() + "%";

            Join<ComplaintAssignment, Complaint> complaint =
                    root.join("complaint", JoinType.INNER);

            return cb.or(
                    cb.like(cb.lower(complaint.get("complaintId").as(String.class)), like),
                    cb.like(cb.lower(complaint.get("citizenName")), like),
                    cb.like(cb.lower(complaint.get("department")), like),
                    cb.like(cb.lower(complaint.get("locationHint")), like),
                    cb.like(cb.lower(complaint.get("description")), like)
            );
        };
    }

    // Filter by complaint priority
    public static Specification<ComplaintAssignment> priority(PriorityType priority) {
        return (root, query, cb) -> {
            if (priority == null) return null;
            return cb.equal(root.get("complaint").get("priority"), priority);
        };
    }

    // Filter by complaint status
    public static Specification<ComplaintAssignment> complaintStatus(ComplaintStatusType status) {
        return (root, query, cb) -> {
            if (status == null) return null;
            return cb.equal(root.get("complaint").get("status"), status);
        };
    }

    // Filter by assignment status (NEW 🔥)
    public static Specification<ComplaintAssignment> assignmentStatus(AssignmentStatusType status) {
        return (root, query, cb) -> {
            if (status == null) return null;
            return cb.equal(root.get("assignmentStatus"), status);
        };
    }

    // Overdue complaints (VERY POWERFUL FILTER 🔥)
    public static Specification<ComplaintAssignment> overdue() {
        return (root, query, cb) ->
                cb.lessThan(root.get("dueAt"), java.time.LocalDateTime.now());
    }
}