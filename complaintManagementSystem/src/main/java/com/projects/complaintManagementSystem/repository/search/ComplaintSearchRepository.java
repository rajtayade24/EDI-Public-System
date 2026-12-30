package com.projects.complaintManagementSystem.repository.search;

import com.projects.complaintManagementSystem.entity.search.ComplaintSearchDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintSearchRepository extends ElasticsearchRepository<ComplaintSearchDocument, String> {

    List<ComplaintSearchDocument> findByComplaintIdContainingIgnoreCaseOrTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            String complaintId,
            String title,
            String description
    );

    List<ComplaintSearchDocument> findByCategoryIgnoreCase(String category);

    List<ComplaintSearchDocument> findByStatusIgnoreCase(String status);

    List<ComplaintSearchDocument> findByDepartmentIgnoreCase(String department);

    List<ComplaintSearchDocument> findByTitleContainingIgnoreCase(String title);
}