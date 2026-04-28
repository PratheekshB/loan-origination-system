package com.loanapplication.loan_origination_system.service;

import com.loanapplication.loan_origination_system.domain.LoanStatus;
import com.loanapplication.loan_origination_system.entity.LoanApplication;
import com.loanapplication.loan_origination_system.notification.NotificationService;
import com.loanapplication.loan_origination_system.repository.LoanApplicationRepository;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadLocalRandom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
@ConditionalOnProperty(name = "los.processing.enabled", havingValue = "true", matchIfMissing = true)
public class LoanProcessingService {

    private static final Logger log = LoggerFactory.getLogger(LoanProcessingService.class);

    @Autowired
    private LoanApplicationRepository loanRepository;

    @Autowired
    private LoanDecisionPolicy decisionPolicy;

    @Autowired
    private LoanApplicationService loanApplicationService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    @Qualifier("loanProcessingExecutor")
    private Executor executor;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Value("${los.processing.batch-size:10}")
    private int batchSize;

    @Value("${los.processing.min-delay-ms:2000}")
    private long minDelayMs;

    @Value("${los.processing.max-delay-ms:5000}")
    private long maxDelayMs;

    @Scheduled(fixedDelayString = "${los.processing.poll-ms:3000}")
    public void pollAppliedLoans() {
        List<Long> loans = transactionTemplate.execute(status -> claimAppliedLoans());
        if (loans == null || loans.isEmpty()) {
            return;
        }
        for (Long loanId : loans) {
            executor.execute(() -> processClaimedLoan(loanId));
        }
    }

    public java.util.List<Long> claimAppliedLoans() {
        return loanRepository.findByStatusForUpdate(LoanStatus.APPLIED, PageRequest.of(0, batchSize))
                .stream()
                .map(loan -> {
                    loan.markProcessing();
                    return loan.getLoanId();
                })
                .toList();
    }

    private void processClaimedLoan(Long loanId) {
        try {
            Thread.sleep(randomDelayMillis());
            transactionTemplate.executeWithoutResult(status -> decideClaimedLoan(loanId));
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            log.warn("Loan processing interrupted for {}", loanId);
        } catch (RuntimeException ex) {
            log.error("Loan processing failed for {}", loanId, ex);
            transactionTemplate.executeWithoutResult(status -> rollbackToApplied(loanId));
        }
    }

    private void decideClaimedLoan(Long loanId) {
        LoanApplication loan = loanRepository.findByLoanIdForUpdate(loanId)
                .orElseThrow(() -> new IllegalStateException("Loan disappeared while processing: " + loanId));
        if (loan.getApplicationStatus() != LoanStatus.PROCESSING) {
            return;
        }

        LoanStatus decision = decisionPolicy.decide(loan);
        if (decision == LoanStatus.UNDER_REVIEW) {
            loanApplicationService.assignForReview(loan);
            return;
        }

        loan.decideBySystem(decision);
        if (decision == LoanStatus.APPROVED_BY_SYSTEM) {
            notificationService.notifyCustomerApproved(loan);
        }
    }

    private void rollbackToApplied(Long loanId) {
        loanRepository.findByLoanIdForUpdate(loanId).ifPresent(loan -> {
            if (loan.getApplicationStatus() == LoanStatus.PROCESSING) {
                loan.decideBySystem(LoanStatus.APPLIED);
            }
        });
    }

    private long randomDelayMillis() {
        long min = minDelayMs;
        long max = Math.max(min, maxDelayMs);
        return ThreadLocalRandom.current().nextLong(min, max + 1);
    }
}
