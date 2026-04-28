package com.loanapplication.loan_origination_system.dto;

import com.loanapplication.loan_origination_system.domain.Decision;
import jakarta.validation.constraints.NotNull;

public record AgentDecisionRequest(@NotNull Decision decision) {
}
