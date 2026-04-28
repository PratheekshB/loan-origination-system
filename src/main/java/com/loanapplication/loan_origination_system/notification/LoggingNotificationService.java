package com.loanapplication.loan_origination_system.notification;

import com.loanapplication.loan_origination_system.entity.Agent;
import com.loanapplication.loan_origination_system.entity.LoanApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class LoggingNotificationService implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(LoggingNotificationService.class);

    @Override
    public void notifyLoanAssigned(LoanApplication loan, Agent agent) {
        log.info("PUSH to agent {} ({}): loan {} assigned for review",
                agent.getName(), agent.getPhone(), loan.getLoanId());
    }

    @Override
    public void notifyManager(LoanApplication loan, Agent manager, Agent assignedAgent) {
        log.info("PUSH to manager {} ({}): loan {} assigned to {}",
                manager.getName(), manager.getPhone(), loan.getLoanId(), assignedAgent.getName());
    }

    @Override
    public void notifyCustomerApproved(LoanApplication loan) {
        log.info("SMS to customer {} ({}): loan {} approved",
                loan.getCustomerName(), loan.getCustomerPhone(), loan.getLoanId());
    }
}
