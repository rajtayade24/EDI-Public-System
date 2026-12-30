package com.projects.complaintManagementSystem.repository.projection;

import java.time.LocalDateTime;

public interface ComplaintSearchRow {
    Long getComplaintDbId();
    String getComplaintId();
    String getTitle();
    String getDescription();
    String getCategory();
    String getStatus();
    String getPriority();
    String getDepartment();
    String getCitizenName();
    String getLocationHint();
    Double getLatitude();
    Double getLongitude();
    LocalDateTime getCreatedAt();
    LocalDateTime getUpdatedAt();
}