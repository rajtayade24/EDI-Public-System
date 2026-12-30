package com.projects.complaintManagementSystem.service.search;

import com.projects.complaintManagementSystem.entity.Complaint;
import com.projects.complaintManagementSystem.entity.search.ComplaintSearchDocument;
import com.projects.complaintManagementSystem.repository.ComplaintRepository;
import com.projects.complaintManagementSystem.repository.search.ComplaintSearchRepository;
import com.projects.complaintManagementSystem.repository.projection.ComplaintSearchRow;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ComplaintSearchSyncService {

    private final ComplaintRepository complaintRepository;
    private final ComplaintSearchRepository complaintSearchRepository;

    @Transactional(readOnly = true)
    public void backfillAllComplaints() {
        List<ComplaintSearchRow> rows = complaintRepository.fetchComplaintSearchRows();

        List<ComplaintSearchDocument> docs = rows.stream()
                .map(row -> ComplaintSearchDocument.builder()
                        .id(row.getComplaintDbId().toString())
                        .complaintDbId(row.getComplaintDbId())
                        .complaintId(row.getComplaintId())
                        .title(row.getTitle())
                        .description(row.getDescription())
                        .category(row.getCategory())
                        .status(row.getStatus())
                        .priority(row.getPriority())
                        .department(row.getDepartment())
                        .citizenName(row.getCitizenName())
                        .locationHint(row.getLocationHint())
                        .latitude(row.getLatitude())
                        .longitude(row.getLongitude())
                        .createdAt(row.getCreatedAt())
                        .updatedAt(row.getUpdatedAt())
                        .build())
                .toList();

        complaintSearchRepository.saveAll(docs);
    }

    public void indexComplaint(Complaint complaint) {
        ComplaintSearchDocument doc = ComplaintSearchDocument.builder()
                .id(complaint.getId().toString())
                .complaintDbId(complaint.getId())
                .complaintId(complaint.getComplaintId())
                .title(complaint.getTitle())
                .description(complaint.getDescription())
                .category(complaint.getCategory() != null ? complaint.getCategory().name() : null)
                .status(complaint.getStatus() != null ? complaint.getStatus().name() : null)
                .priority(complaint.getPriority() != null ? complaint.getPriority().name() : null)
                .department(complaint.getDepartment() != null ? complaint.getDepartment().getName() : null)
                .citizenName(complaint.getUser() != null
                        ? complaint.getUser().getFirstName() + " " + complaint.getUser().getLastName()
                        : null)
                .locationHint(complaint.getLocationHint())
                .latitude(complaint.getLatitude())
                .longitude(complaint.getLongitude())
                .createdAt(complaint.getCreatedAt())
                .updatedAt(complaint.getUpdatedAt())
                .build();

        complaintSearchRepository.save(doc);
    }

    public void deleteComplaintIndex(Long complaintDbId) {
        complaintSearchRepository.findById(complaintDbId.toString())
                .ifPresent(complaintSearchRepository::delete);
    }
}