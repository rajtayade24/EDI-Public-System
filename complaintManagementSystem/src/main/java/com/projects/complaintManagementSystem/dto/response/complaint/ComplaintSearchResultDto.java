package com.projects.complaintManagementSystem.dto.response.complaint;

import com.projects.complaintManagementSystem.entity.search.ComplaintSearchDocument;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplaintSearchResultDto {

    private String id;
    private Long complaintDbId;
    private String complaintId;
    private String title;
    private String description;
    private String category;
    private String status;
    private String priority;
    private String department;
    private String departmentName;
    private String officerName;
    private String citizenName;
    private String locationHint;
    private Double latitude;
    private Double longitude;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ComplaintSearchResultDto from(ComplaintSearchDocument doc) {
        if (doc == null) {
            return null;
        }
        return ComplaintSearchResultDto.builder()
                .id(doc.getId())
                .complaintDbId(doc.getComplaintDbId())
                .complaintId(doc.getComplaintId())
                .title(doc.getTitle())
                .description(doc.getDescription())
                .category(doc.getCategory())
                .status(doc.getStatus())
                .priority(doc.getPriority())
                .department(doc.getDepartment())
                .departmentName(doc.getDepartmentName())
                .officerName(doc.getOfficerName())
                .citizenName(doc.getCitizenName())
                .locationHint(doc.getLocationHint())
                .latitude(doc.getLatitude())
                .longitude(doc.getLongitude())
                .createdAt(doc.getCreatedAt())
                .updatedAt(doc.getUpdatedAt())
                .build();
    }
}
