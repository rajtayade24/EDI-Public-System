package com.projects.complaintManagementSystem.entity;

import com.projects.complaintManagementSystem.enums.AssignmentStatusType;
import com.projects.complaintManagementSystem.enums.AssignmentType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "complaint_assignments")
public class ComplaintAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Complaint
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "complaint_id", nullable = false)
    private Complaint complaint;

    // Assigned Officer
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "officer_id", nullable = false)
    private User officer;

    // Who assigned (AUTO -> system, MANUAL -> admin)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by")
    private User assignedBy;

    // ACTIVE assignment flag
    @Column(nullable = false)
    private boolean active = true;

    // AUTO / MANUAL
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AssignmentType assignmentType;

    // PENDING / ACCEPTED / REASSIGNED / REJECTED
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AssignmentStatusType assignmentStatus;

    // AI matching score (0–100)
    @Column
    private Double matchScore;

    // Why this officer was selected
    @Column(length = 1000)
    private String routingReason;

    // General remarks
    @Column(length = 1000)
    private String remarks;

    // SLA deadline
    private LocalDateTime dueAt;

    // Officer accepted time
    private LocalDateTime acceptedAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // Complaint closed time
    private LocalDateTime closedAt;

    // Assigned createdAt
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime assignedAt;
}