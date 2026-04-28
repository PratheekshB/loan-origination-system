package com.loanapplication.loan_origination_system.service;

import com.loanapplication.loan_origination_system.domain.LoanStatus;
import com.loanapplication.loan_origination_system.domain.LoanType;
import com.loanapplication.loan_origination_system.entity.LoanApplication;
import org.springframework.stereotype.Component;

@Component
public class LoanDecisionPolicy {

    public LoanStatus decide(LoanApplication loan) {
        if (loan.getLoanAmount() > 1000000) {
            return LoanStatus.REJECTED_BY_SYSTEM;
        }
        if (loan.getLoanType() == LoanType.HOME || loan.getLoanAmount() > 500000) {
            return LoanStatus.UNDER_REVIEW;
        }
        return LoanStatus.APPROVED_BY_SYSTEM;
    }
}
