package com.projects.complaintManagementSystem.repository;

import com.projects.complaintManagementSystem.entity.Complaint;
import com.projects.complaintManagementSystem.entity.Escalation;
import com.projects.complaintManagementSystem.enums.EscalationLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface EscalationRepository extends JpaRepository<Escalation, Long>, JpaSpecificationExecutor<Escalation> {

    boolean existsByComplaintAndLevel(Complaint complaint, EscalationLevel level);

    Optional<Escalation> findByComplaint_Id(Long complaintId);
}