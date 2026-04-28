package com.loanapplication.loan_origination_system.dto;

import com.loanapplication.loan_origination_system.domain.LoanType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LoanRequest(
        @NotBlank String customerName,
        @NotBlank String customerPhone,
        @NotNull Double loanAmount,
        @NotNull LoanType loanType
) {
}
