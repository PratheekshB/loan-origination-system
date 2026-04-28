package com.loanapplication.loan_origination_system.controller;

import com.loanapplication.loan_origination_system.domain.LoanStatus;
import com.loanapplication.loan_origination_system.dto.LoanRequest;
import com.loanapplication.loan_origination_system.dto.LoanResponse;
import com.loanapplication.loan_origination_system.dto.StatusCountResponse;
import com.loanapplication.loan_origination_system.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/loans")
public class LoanController {

    @Autowired
    private LoanService loanService;

    @PostMapping
    public LoanResponse createLoan(@Valid @RequestBody LoanRequest request) {
        return loanService.createLoan(request);
    }

    @GetMapping
    public Page<LoanResponse> getLoansByStatus(
            @RequestParam(required = false) LoanStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return loanService.getLoansByStatus(status, page, Math.min(size, 100));
    }

    @GetMapping("/status-count")
    public StatusCountResponse getStatusCount() {
        return loanService.getStatusCount();
    }

    @GetMapping("/{loanId}")
    public LoanResponse getLoan(@PathVariable Long loanId) {
        return loanService.getLoanById(loanId);
    }
}
