package com.loanapplication.loan_origination_system.controller;

import com.loanapplication.loan_origination_system.dto.AgentDecisionRequest;
import com.loanapplication.loan_origination_system.dto.LoanResponse;
import com.loanapplication.loan_origination_system.service.LoanService;
import jakarta.validation.Valid;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/agents")
public class AgentController {

    @Autowired
    private LoanService loanService;

    @GetMapping("/{agentId}/loans")
    public List<LoanResponse> getLoansByAgent(@PathVariable Long agentId) {
        return loanService.getLoansByAgent(agentId);
    }

    @PutMapping("/{agentId}/loans/{loanId}/decision")
    public LoanResponse decide(
            @PathVariable Long agentId,
            @PathVariable Long loanId,
            @Valid @RequestBody AgentDecisionRequest request
    ) {
        return loanService.agentDecision(agentId, loanId, request);
    }
}
