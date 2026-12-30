package com.projects.complaintManagementSystem.repository;

import com.projects.complaintManagementSystem.entity.Complaint;
import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.enums.PriorityType;
import com.projects.complaintManagementSystem.repository.projection.ComplaintSearchRow;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public interface ComplaintRepository extends JpaRepository<Complaint, Long>, JpaSpecificationExecutor<Complaint> {
    List<Complaint> findByUser_IdOrderByCreatedAtDesc(Long userId);


    List<Complaint> findByDepartment_IdOrderByCreatedAtDesc(Long departmentId);

    List<Complaint> findByStatusOrderByCreatedAtDesc(ComplaintStatusType status);

    Optional<Complaint> findByComplaintId(String complaintId);

    List<Complaint> findTop5ByUser_IdOrderByCreatedAtDesc(Long userId);

    long countByUser_Id(Long userId);

    long countByUser_IdAndStatus(Long userId, ComplaintStatusType status);

    long countByUser_IdAndPriority(Long userId, PriorityType priority);

    List<Complaint> findTop5ByDepartment_IdOrderByCreatedAtDesc(Long departmentId);

    List<Complaint> findAllByOrderByCreatedAtDesc();

    List<Complaint> findTop5ByOrderByCreatedAtDesc();

    long countByStatus(ComplaintStatusType status);

    long countByPriority(PriorityType priority);

    long countByDepartment_Id(Long departmentId);

    long countByDepartment_IdAndStatus(Long departmentId, ComplaintStatusType status);

    long countByDepartment_IdAndPriority(Long departmentId, PriorityType priority);

    @Query(value = """
        SELECT
            c.id AS complaintDbId,
            c.complaint_id AS complaintId,
            c.title AS title,
            c.description AS description,
            c.category AS category,
            c.status AS status,
            c.priority AS priority,
            COALESCE(d.name, '') AS department,
            CONCAT(COALESCE(u.first_name, ''), ' ', COALESCE(u.last_name, '')) AS citizenName,
            c.location_hint AS locationHint,
            c.latitude AS latitude,
            c.longitude AS longitude,
            c.created_at AS createdAt,
            c.updated_at AS updatedAt
        FROM complaints c
        JOIN users u ON c.user_id = u.id
        LEFT JOIN departments d ON c.department_id = d.id
        """, nativeQuery = true)
    List<ComplaintSearchRow> fetchComplaintSearchRows();

}