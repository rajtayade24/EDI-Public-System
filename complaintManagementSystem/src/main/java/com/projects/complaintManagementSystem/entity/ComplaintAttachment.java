//package com.projects.complaintManagementSystem.entity;
//
//import jakarta.persistence.*;
//import lombok.*;
//import org.hibernate.annotations.CreationTimestamp;
//
//import java.time.LocalDateTime;
//
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
//@Entity
//@Table(name = "complaint_attachments")
//public class ComplaintAttachment {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @ManyToOne(fetch = FetchType.LAZY, optional = false)
//    @JoinColumn(name = "complaint_id", nullable = false)
//    private Complaint complaint;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "uploaded_by")
//    private User uploadedBy;
//
//    @Column(nullable = false, length = 1000)
//    private String fileUrl;
//
//    @Column(length = 100)
//    private String fileName;
//
//    @Column(length = 50)
//    private String fileType; // image/png, application/pdf, etc.
//
//    @CreationTimestamp
//    @Column(nullable = false, updatable = false)
//    private LocalDateTime createdAt;
//}