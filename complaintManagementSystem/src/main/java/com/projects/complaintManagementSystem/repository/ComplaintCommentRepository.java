package com.projects.complaintManagementSystem.repository;

import com.projects.complaintManagementSystem.entity.ComplaintComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ComplaintCommentRepository extends JpaRepository<ComplaintComment, Long>, JpaSpecificationExecutor<ComplaintComment> {

    List<ComplaintComment> findByComplaint_IdAndVisibleToCitizenTrueOrderByCreatedAtAsc(Long complaintId);

    List<ComplaintComment> findByComplaint_IdOrderByCreatedAtAsc(Long complaintId);
}
