package com.projects.complaintManagementSystem.entity;

import jakarta.persistence.Embeddable;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Embeddable
public class ComplaintFile {

    private String url;

    private String publicId;

    private String resourceType;
}