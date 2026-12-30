package com.projects.complaintManagementSystem.repository;

import com.projects.complaintManagementSystem.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    Optional<Feedback> findByComplaint_Id(Long complaintId);

    boolean existsByComplaint_Id(Long complaintId);

    List<Feedback> findByUser_Id(Long userId);

    List<Feedback> findAllByOrderByCreatedAtDesc();

    List<Feedback> findByComplaint_Assignments_Officer_Id(Long officerId);

    List<Feedback> findByComplaint_IdIn(List<Long> complaintIds);

    List<Feedback> findByComplaint_Department_Id(Long departmentId);
}