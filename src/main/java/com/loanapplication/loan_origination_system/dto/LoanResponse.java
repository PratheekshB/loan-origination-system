package com.loanapplication.loan_origination_system.dto;

import com.loanapplication.loan_origination_system.domain.LoanStatus;
import com.loanapplication.loan_origination_system.domain.LoanType;
import com.loanapplication.loan_origination_system.entity.LoanApplication;

import java.time.LocalDateTime;

public record LoanResponse(
        Long loanId,
        String customerName,
        String customerPhone,
        Double loanAmount,
        LoanType loanType,
        LoanStatus status,
        LocalDateTime createdAt
) {
    public static LoanResponse from(LoanApplication loan) {
        return new LoanResponse(
                loan.getLoanId(),
                loan.getCustomerName(),
                loan.getCustomerPhone(),
                loan.getLoanAmount(),
                loan.getLoanType(),
                loan.getApplicationStatus(),
                loan.getCreatedAt()
        );
    }
}
