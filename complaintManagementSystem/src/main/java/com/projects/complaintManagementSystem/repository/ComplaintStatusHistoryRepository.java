package com.projects.complaintManagementSystem.repository;

import com.projects.complaintManagementSystem.entity.ComplaintStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComplaintStatusHistoryRepository extends JpaRepository<ComplaintStatusHistory, Long> {

    List<ComplaintStatusHistory> findAllByOrderByCreatedAtDesc();

    List<ComplaintStatusHistory> findByComplaintIdOrderByCreatedAtDesc(Long complaintId);

    List<ComplaintStatusHistory> findByComplaint_User_IdOrderByCreatedAtAsc(Long userId);

    List<ComplaintStatusHistory> findByComplaint_Department_IdOrderByCreatedAtAsc(Long departmentId);

    List<ComplaintStatusHistory> findByComplaint_IdOrderByCreatedAtAsc(Long complaintId);
}