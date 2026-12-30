package com.projects.complaintManagementSystem.repository;

import com.projects.complaintManagementSystem.entity.AIAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AIAnalysisRepository extends JpaRepository<AIAnalysis, Long> {
    Optional<AIAnalysis> findByComplaint_Id(Long complaintId);
}