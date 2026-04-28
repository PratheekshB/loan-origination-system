package com.loanapplication.loan_origination_system.notification;

import com.loanapplication.loan_origination_system.entity.Agent;
import com.loanapplication.loan_origination_system.entity.LoanApplication;

public interface NotificationService {
    void notifyLoanAssigned(LoanApplication loan, Agent agent);

    void notifyManager(LoanApplication loan, Agent manager, Agent assignedAgent);

    void notifyCustomerApproved(LoanApplication loan);
}
