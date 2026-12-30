package com.projects.complaintManagementSystem.repository;

import com.projects.complaintManagementSystem.entity.ComplaintAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ComplaintAssignmentRepository extends JpaRepository<ComplaintAssignment, Long>,
        JpaSpecificationExecutor<ComplaintAssignment> {

    List<ComplaintAssignment> findByOfficer_IdOrderByAssignedAtDesc(Long officerId);


    Optional<ComplaintAssignment> findByComplaint_Id(Long complaintId);

    List<ComplaintAssignment> findAllByOrderByAssignedAtDesc();

    @Query("""
                select count(ca)
                from ComplaintAssignment ca
                where ca.officer.id = :officerId
                  and ca.complaint.status in ('PENDING','IN_PROGRESS')
            """)
    int countActiveAssignmentsByOfficerId(@Param("officerId") Long officerId);

    Optional<ComplaintAssignment> findByComplaint_IdAndActiveTrue(Long complaintId);


    List<ComplaintAssignment> findTop5ByOfficer_IdOrderByAssignedAtDesc(Long officerId);

    long countByActiveTrue();

    long countByOfficer_IdAndActiveTrue(Long officerId);

    long countByActiveTrueAndDueAtBefore(LocalDateTime before);

    long countByActiveTrueAndDueAtBetween(LocalDateTime start, LocalDateTime end);

    List<ComplaintAssignment> findByComplaint_Department_IdOrderByAssignedAtDesc(Long departmentId);

    Optional<ComplaintAssignment> findFirstByComplaint_IdAndActiveTrueOrderByAssignedAtDesc(Long complaintId);

    Optional<ComplaintAssignment>   findByComplaint_IdAndOfficer_IdAndActiveTrue(Long id, Long id1);

    Optional<ComplaintAssignment> findByComplaintIdAndOfficerId(
            Long complaintId,
            Long officerId
    );
}