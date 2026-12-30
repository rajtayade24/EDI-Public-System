package com.projects.complaintManagementSystem.repository;

import com.projects.complaintManagementSystem.entity.SlaPolicy;
import com.projects.complaintManagementSystem.enums.PriorityType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface SlaPolicyRepository extends JpaRepository<SlaPolicy, Long>, JpaSpecificationExecutor<SlaPolicy> {

    boolean existsByDepartment_IdAndPriority(Long departmentId, PriorityType priority);

    Optional<SlaPolicy> findByDepartment_IdAndPriority(Long departmentId, PriorityType priority);
}
