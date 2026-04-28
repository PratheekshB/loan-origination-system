package com.loanapplication.loan_origination_system.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.loanapplication.loan_origination_system.domain.LoanStatus;
import com.loanapplication.loan_origination_system.domain.LoanType;
import com.loanapplication.loan_origination_system.entity.LoanApplication;
import org.junit.jupiter.api.Test;

class LoanDecisionPolicyTest {

    private final LoanDecisionPolicy policy = new LoanDecisionPolicy();

    @Test
    void approvesSmallPersonalLoan() {
        LoanApplication loan = new LoanApplication("Asha", "9999999999", 250000.0, LoanType.PERSONAL);

        assertThat(policy.decide(loan)).isEqualTo(LoanStatus.APPROVED_BY_SYSTEM);
    }

    @Test
    void sendsHomeLoanForHumanReview() {
        LoanApplication loan = new LoanApplication("Ravi", "9999999998", 450000.0, LoanType.HOME);

        assertThat(policy.decide(loan)).isEqualTo(LoanStatus.UNDER_REVIEW);
    }

    @Test
    void rejectsVeryLargeLoan() {
        LoanApplication loan = new LoanApplication("Neha", "9999999997", 1500000.0, LoanType.BUSINESS);

        assertThat(policy.decide(loan)).isEqualTo(LoanStatus.REJECTED_BY_SYSTEM);
    }
}
