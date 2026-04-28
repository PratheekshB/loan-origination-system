package com.loanapplication.loan_origination_system.dto;

import com.loanapplication.loan_origination_system.domain.LoanStatus;

public record StatusCountRow(LoanStatus status, long count) {
}
