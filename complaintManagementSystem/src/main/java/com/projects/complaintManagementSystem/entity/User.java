package com.projects.complaintManagementSystem.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.projects.complaintManagementSystem.enums.AccountStatusType;
import com.projects.complaintManagementSystem.enums.AuthProviderType;
import com.projects.complaintManagementSystem.enums.RoleType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_users_provider", columnList = "provider_type, provider_id"),
        @Index(name = "idx_users_role", columnList = "role"),
        @Index(name = "idx_users_department", columnList = "department_id"),
        @Index(name = "idx_users_account_status", columnList = "account_status_type")
})
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String firstName;

    @Column(length = 50)
    private String middleName;

    @Column(nullable = false, length = 50)
    private String lastName;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false, unique = true)
    private String mobile;

    @JsonIgnore
    @Column(nullable = false, unique = true)
    private String password;

    @JsonManagedReference
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Address> addresses = new ArrayList<>();

    @JsonManagedReference
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Complaint> complaints = new ArrayList<>();

    @OneToOne(
            mappedBy = "user",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private OfficerProfile officerProfile;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Notification> notifications = new ArrayList<>();

    @JsonManagedReference
    @OneToMany(mappedBy = "officer", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ComplaintAssignment> assignedComplaints = new ArrayList<>();

    @JsonManagedReference
    @OneToMany(mappedBy = "assignedBy", cascade = CascadeType.ALL)
    @Builder.Default
    private List<ComplaintAssignment> assignmentsMade = new ArrayList<>();

    @JsonManagedReference
    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ComplaintComment> comments = new ArrayList<>();

//    @JsonManagedReference
//    @OneToMany(mappedBy = "uploadedBy", cascade = CascadeType.ALL, orphanRemoval = true)
//    @Builder.Default
//    private List<ComplaintAttachment> uploadedAttachments = new ArrayList<>();

    @JsonManagedReference
    @OneToMany(mappedBy = "actor", cascade = CascadeType.ALL)
    @Builder.Default
    private List<AuditLog> auditLogs = new ArrayList<>();

    @JsonManagedReference
    @OneToMany(mappedBy = "escalatedTo", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Escalation> escalationsReceived = new ArrayList<>();

    @JsonManagedReference
    @OneToMany(mappedBy = "updatedBy", cascade = CascadeType.ALL)
    @Builder.Default
    private List<ComplaintStatusHistory> statusUpdates = new ArrayList<>();

    @JsonManagedReference
    @OneToMany(mappedBy = "fromOfficer", cascade = CascadeType.ALL)
    @Builder.Default
    private List<ComplaintTransferHistory> transfersFrom = new ArrayList<>();

    @JsonManagedReference
    @OneToMany(mappedBy = "toOfficer", cascade = CascadeType.ALL)
    @Builder.Default
    private List<ComplaintTransferHistory> transfersTo = new ArrayList<>();

    @JsonManagedReference
    @OneToMany(mappedBy = "transferredBy", cascade = CascadeType.ALL)
    @Builder.Default
    private List<ComplaintTransferHistory> transfersDone = new ArrayList<>();

    @JsonManagedReference
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Feedback> feedbacks = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoleType role = RoleType.CITIZEN;

    @ManyToOne
    @JoinColumn(name = "department_id")
    private Department department;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatusType accountStatusType = AccountStatusType.PENDING;

    @Column(nullable = false)
    private boolean emailVerified = false;

    @Column(nullable = false)
    private boolean mobileVerified = false;

    private String providerId;

    @Enumerated(EnumType.STRING)
    private AuthProviderType providerType;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getUsername() {
        return email != null ? email : mobile;
    }

    @Override
    public boolean isEnabled() {
        return accountStatusType == AccountStatusType.ACTIVE;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
}