package com.loanapplication.loan_origination_system.entity;

import com.loanapplication.loan_origination_system.domain.LoanStatus;
import com.loanapplication.loan_origination_system.domain.LoanType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.LocalDateTime;

@Entity
@Table(name = "loan_applications", indexes = {
        @Index(name = "idx_loans_status", columnList = "application_status"),
        @Index(name = "idx_loans_customer_status", columnList = "customer_phone,application_status"),
        @Index(name = "idx_loans_assigned_agent", columnList = "assigned_agent_id")
})
public class LoanApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "loan_id", nullable = false)
    private Long loanId;

    @Column(nullable = false)
    private String customerName;

    @Column(nullable = false, length = 20)
    private String customerPhone;

    @Column(nullable = false)
    private Double loanAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private LoanType loanType;

    @Enumerated(EnumType.STRING)
    @Column(name = "application_status", nullable = false, length = 30)
    private LoanStatus applicationStatus = LoanStatus.APPLIED;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_agent_id")
    private Agent assignedAgent;

    @Version
    private Long version;

    protected LoanApplication() {
    }

    public LoanApplication(String customerName, String customerPhone, Double loanAmount, LoanType loanType) {
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.loanAmount = loanAmount;
        this.loanType = loanType;
        this.applicationStatus = LoanStatus.APPLIED;
    }

    @PrePersist
    void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getLoanId() {
        return loanId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public Double getLoanAmount() {
        return loanAmount;
    }

    public LoanType getLoanType() {
        return loanType;
    }

    public LoanStatus getApplicationStatus() {
        return applicationStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Agent getAssignedAgent() {
        return assignedAgent;
    }

    public void markProcessing() {
        this.applicationStatus = LoanStatus.PROCESSING;
    }

    public void decideBySystem(LoanStatus status) {
        this.applicationStatus = status;
    }

    public void assignForReview(Agent agent) {
        this.assignedAgent = agent;
        this.applicationStatus = LoanStatus.UNDER_REVIEW;
    }

    public void decideByAgent(LoanStatus status) {
        this.applicationStatus = status;
    }
}
