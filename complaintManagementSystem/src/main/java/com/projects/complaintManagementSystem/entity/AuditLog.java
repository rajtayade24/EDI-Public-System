package com.projects.complaintManagementSystem.entity;

import com.projects.complaintManagementSystem.enums.ActionType;
import com.projects.complaintManagementSystem.enums.EntityNameType;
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
@Table(
        name = "audit_logs",
        indexes = {
                @Index(name = "idx_audit_actor_id", columnList = "actor_id"),
                @Index(name = "idx_audit_action_type", columnList = "actionType"),
                @Index(name = "idx_audit_entity_name", columnList = "entityName"),
                @Index(name = "idx_audit_entity_id", columnList = "entityId"),
                @Index(name = "idx_audit_created_at", columnList = "createdAt")
        }
)
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id")
    private User actor;

    @Column(nullable = false, length = 100)
    @Enumerated(EnumType.STRING)
    private ActionType actionType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 100)
    private EntityNameType entityName;

    @Column(nullable = false)
    private Long entityId;

    @Lob
    @Column(length = 1000)
    private String oldValue;

    @Lob
    @Column(length = 1000)
    private String newValue;

    @Lob
    @Column(length = 1000)
    private String remarks;

    @Column(length = 45)
    private String ipAddress;

    @Column(length = 500)
    private String userAgent;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}