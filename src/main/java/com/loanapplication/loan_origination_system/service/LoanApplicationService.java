package com.loanapplication.loan_origination_system.service;

import com.loanapplication.loan_origination_system.domain.Decision;
import com.loanapplication.loan_origination_system.domain.LoanStatus;
import com.loanapplication.loan_origination_system.dto.AgentDecisionRequest;
import com.loanapplication.loan_origination_system.dto.LoanRequest;
import com.loanapplication.loan_origination_system.dto.LoanResponse;
import com.loanapplication.loan_origination_system.dto.StatusCountRow;
import com.loanapplication.loan_origination_system.dto.StatusCountResponse;
import com.loanapplication.loan_origination_system.dto.TopCustomerResponse;
import com.loanapplication.loan_origination_system.entity.Agent;
import com.loanapplication.loan_origination_system.entity.LoanApplication;
import com.loanapplication.loan_origination_system.notification.NotificationService;
import com.loanapplication.loan_origination_system.repository.AgentRepository;
import com.loanapplication.loan_origination_system.repository.LoanApplicationRepository;
import jakarta.persistence.EntityNotFoundException;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoanApplicationService implements LoanService {

    @Autowired
    private LoanApplicationRepository loanRepository;

    @Autowired
    private AgentRepository agentRepository;

    @Autowired
    private NotificationService notificationService;

    @Transactional
    @Override
    public LoanResponse createLoan(LoanRequest request) {
        LoanApplication loan = new LoanApplication(
                request.customerName(),
                request.customerPhone(),
                request.loanAmount(),
                request.loanType()
        );
        return LoanResponse.from(loanRepository.save(loan));
    }

    @Transactional(readOnly = true)
    @Override
    public Page<LoanResponse> getLoansByStatus(LoanStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<LoanApplication> loans = status == null
                ? loanRepository.findAll(pageable)
                : loanRepository.findByApplicationStatus(status, pageable);
        return loans.map(LoanResponse::from);
    }

    @Transactional(readOnly = true)
    @Override
    public StatusCountResponse getStatusCount() {
        Map<LoanStatus, Long> enumCounts = new EnumMap<>(LoanStatus.class);
        for (LoanStatus status : LoanStatus.values()) {
            enumCounts.put(status, 0L);
        }
        for (StatusCountRow row : loanRepository.countByStatus()) {
            enumCounts.put(row.status(), row.count());
        }

        Map<String, Long> counts = new HashMap<>();
        for (Map.Entry<LoanStatus, Long> entry : enumCounts.entrySet()) {
            counts.put(entry.getKey().name(), entry.getValue());
        }
        return new StatusCountResponse(counts);
    }

    @Transactional(readOnly = true)
    @Override
    public List<TopCustomerResponse> getTopCustomers() {
        return loanRepository.findTopApprovedCustomers(PageRequest.of(0, 3));
    }

    @Transactional(readOnly = true)
    @Override
    public LoanResponse getLoanById(Long loanId) {
        return loanRepository.findById(loanId)
                .map(LoanResponse::from)
                .orElseThrow(() -> new EntityNotFoundException("Loan not found: " + loanId));
    }

    @Transactional(readOnly = true)
    @Override
    public List<LoanResponse> getLoansByAgent(Long agentId) {
        return loanRepository.findByAssignedAgentId(agentId)
                .stream()
                .map(LoanResponse::from)
                .toList();
    }

    @Transactional
    @Override
    public LoanResponse agentDecision(Long agentId, Long loanId, AgentDecisionRequest request) {
        LoanApplication loan = loanRepository.findByLoanIdForUpdate(loanId)
                .orElseThrow(() -> new EntityNotFoundException("Loan not found: " + loanId));

        if (loan.getApplicationStatus() != LoanStatus.UNDER_REVIEW) {
            throw new IllegalStateException("Loan is not under review");
        }
        Agent assignedAgent = loan.getAssignedAgent();
        if (assignedAgent == null || !assignedAgent.getId().equals(agentId)) {
            throw new IllegalStateException("Loan is not assigned to this agent");
        }

        LoanStatus status = request.decision() == Decision.APPROVE
                ? LoanStatus.APPROVED_BY_AGENT
                : LoanStatus.REJECTED_BY_AGENT;
        loan.decideByAgent(status);
        if (status == LoanStatus.APPROVED_BY_AGENT) {
            notificationService.notifyCustomerApproved(loan);
        }
        return LoanResponse.from(loan);
    }

    @Transactional
    public boolean assignForReview(LoanApplication loan) {
        Agent agent = agentRepository.findFirstAvailableForUpdate()
                .orElseThrow(() -> new IllegalStateException("No available agent found"));
        loan.assignForReview(agent);
        notificationService.notifyLoanAssigned(loan, agent);
        if (agent.getManager() != null) {
            notificationService.notifyManager(loan, agent.getManager(), agent);
        }
        return true;
    }
}
