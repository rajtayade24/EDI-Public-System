package com.projects.complaintManagementSystem.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
        name = "officer_profiles",
        indexes = {
                @Index(name = "idx_employee_id", columnList = "employeeId"),
                @Index(name = "idx_official_email", columnList = "officialEmail")
        }
)
public class OfficerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String employeeId;

    @Column(unique = true)
    private String officialEmail;

    private String officeMobile;
    private String designation;
    private String officeAddress;
    private LocalDateTime joiningDate;
    private LocalDateTime lastLoginAt;
    private String accessScope;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    //    private String reportingTo; // optional: manager/admin name or id
//    private String accessScope;  // optional: DEPARTMENT / CITY / STATE / SYSTEM

    // OTHER OPTIONAL
//    private String officeIdCardNumber;
//    private String profileImageUrl;
//    private String emergencyContact;
//    private String officeShift;
//    private String remarks;
}