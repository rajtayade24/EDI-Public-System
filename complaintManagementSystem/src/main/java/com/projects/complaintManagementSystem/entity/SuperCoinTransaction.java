package com.projects.complaintManagementSystem.entity;


import com.projects.complaintManagementSystem.enums.CoinTransactionType;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
public class SuperCoinTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "wallet_id", nullable = false)
    private SuperCoinWallet wallet;

    @ManyToOne
    @JoinColumn(name = "complaint_id")
    private Complaint complaint;

    @Enumerated(EnumType.STRING)
    private CoinTransactionType transactionType;

    private Long amount;

    private String reason;

    private Long balanceAfterTransaction;

    @CreationTimestamp
    private LocalDateTime createdAt;
}