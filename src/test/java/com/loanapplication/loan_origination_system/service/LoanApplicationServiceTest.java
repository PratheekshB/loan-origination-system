package com.loanapplication.loan_origination_system.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.loanapplication.loan_origination_system.domain.Decision;
import com.loanapplication.loan_origination_system.domain.LoanStatus;
import com.loanapplication.loan_origination_system.domain.LoanType;
import com.loanapplication.loan_origination_system.dto.AgentDecisionRequest;
import com.loanapplication.loan_origination_system.dto.LoanRequest;
import com.loanapplication.loan_origination_system.dto.LoanResponse;
import com.loanapplication.loan_origination_system.entity.Agent;
import com.loanapplication.loan_origination_system.entity.LoanApplication;
import com.loanapplication.loan_origination_system.repository.AgentRepository;
import com.loanapplication.loan_origination_system.repository.LoanApplicationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
class LoanApplicationServiceTest {

    @Autowired
    private LoanApplicationService loanApplicationService;

    @Autowired
    private LoanApplicationRepository loanRepository;

    @Autowired
    private AgentRepository agentRepository;

    @Test
    void submitCreatesAppliedLoan() {
        LoanResponse response = loanApplicationService.createLoan(new LoanRequest(
                "Asha", "9999999999", 200000.0, LoanType.PERSONAL));

        assertThat(response.loanId()).isNotNull();
        assertThat(response.status()).isEqualTo(LoanStatus.APPLIED);
        assertThat(response.createdAt()).isNotNull();
    }

    @Test
    @Transactional
    void assignedAgentCanApproveUnderReviewLoan() {
        Agent manager = agentRepository.save(new Agent("Manager", "+911111111111", true, null));
        Agent agent = agentRepository.save(new Agent("Agent", "+912222222222", true, manager));
        LoanApplication loan = new LoanApplication("Ravi", "8888888888", 600000.0, LoanType.BUSINESS);
        loan.assignForReview(agent);
        loanRepository.saveAndFlush(loan);

        LoanResponse response = loanApplicationService.agentDecision(
                agent.getId(),
                loan.getLoanId(),
                new AgentDecisionRequest(Decision.APPROVE));

        assertThat(response.status()).isEqualTo(LoanStatus.APPROVED_BY_AGENT);
    }

    @Test
    @Transactional
    void assignedAgentCanRejectUnderReviewLoan() {
        Agent manager = agentRepository.save(new Agent("Reject Manager", "+913333333333", true, null));
        Agent agent = agentRepository.save(new Agent("Reject Agent", "+914444444444", true, manager));
        LoanApplication loan = new LoanApplication("Neha", "7777777777", 700000.0, LoanType.BUSINESS);
        loan.assignForReview(agent);
        loanRepository.saveAndFlush(loan);

        LoanResponse response = loanApplicationService.agentDecision(
                agent.getId(),
                loan.getLoanId(),
                new AgentDecisionRequest(Decision.REJECT));

        assertThat(response.status()).isEqualTo(LoanStatus.REJECTED_BY_AGENT);
    }
}
