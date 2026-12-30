package com.projects.complaintManagementSystem.entity.search;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(indexName = "complaints_search")
public class ComplaintSearchDocument {

    @Id
    private String id;

    private Long complaintDbId;

    @Field(type = FieldType.Keyword)
    private String complaintId;

    @Field(type = FieldType.Text)
    private String title;

    @Field(type = FieldType.Text)
    private String description;

    @Field(type = FieldType.Keyword)
    private String category;

    @Field(type = FieldType.Keyword)
    private String status;

    @Field(type = FieldType.Keyword)
    private String priority;

    @Field(type = FieldType.Keyword)
    private String department;

    @Field(type = FieldType.Text)
    private String departmentName;

    @Field(type = FieldType.Text)
    private String officerName;

    @Field(type = FieldType.Text)
    private String citizenName;

    @Field(type = FieldType.Text)
    private String locationHint;

    @Field(type = FieldType.Double)
    private Double latitude;

    @Field(type = FieldType.Double)
    private Double longitude;

    @Field(type = FieldType.Date)
    private LocalDateTime createdAt;

    @Field(type = FieldType.Date)
    private LocalDateTime updatedAt;
}