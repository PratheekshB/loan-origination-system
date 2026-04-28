package com.loanapplication.loan_origination_system.service;

import com.loanapplication.loan_origination_system.domain.LoanStatus;
import com.loanapplication.loan_origination_system.dto.AgentDecisionRequest;
import com.loanapplication.loan_origination_system.dto.LoanResponse;
import com.loanapplication.loan_origination_system.dto.LoanRequest;
import com.loanapplication.loan_origination_system.dto.StatusCountResponse;
import com.loanapplication.loan_origination_system.dto.TopCustomerResponse;

import java.util.List;

import org.springframework.data.domain.Page;

public interface LoanService {

    LoanResponse createLoan(LoanRequest request);

    Page<LoanResponse> getLoansByStatus(LoanStatus status, int page, int size);

    StatusCountResponse getStatusCount();

    LoanResponse getLoanById(Long loanId);

    List<LoanResponse> getLoansByAgent(Long agentId);

    LoanResponse agentDecision(Long agentId, Long loanId, AgentDecisionRequest request);

    List<TopCustomerResponse> getTopCustomers();
}
