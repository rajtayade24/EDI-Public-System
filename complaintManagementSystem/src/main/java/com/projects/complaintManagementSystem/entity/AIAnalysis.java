package com.projects.complaintManagementSystem.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "ai_analyses")
public class AIAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "complaint_id", nullable = false, unique = true)
    private Complaint complaint;

    @Column(nullable = false, length = 100)
    private String predictedCategory;

    @Column(nullable = false, length = 50)
    private String predictedPriority;

    @Column(nullable = false)
    private Double sentimentScore;

    @Column(nullable = false)
    private Boolean imageVerified;

    @Column(nullable = false)
    private Double confidenceScore;

    private Integer fraudScore;
    private String fraudLevel;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime processedAt;
}