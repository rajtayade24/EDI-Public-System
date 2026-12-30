package com.projects.complaintManagementSystem.entity;

import com.projects.complaintManagementSystem.enums.PriorityType;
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
@Table(
        name = "sla_policies",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"department_id", "priority"})
        }
)
public class SlaPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private PriorityType priority;

    @Column(nullable = false)
    private Integer dueHours; // example: HIGH=24, MEDIUM=48, LOW=72

    @Column(nullable = false)
    private Integer escalationHours; // when to escalate if not handled

    @Column(nullable = false)
    private boolean active = true;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}