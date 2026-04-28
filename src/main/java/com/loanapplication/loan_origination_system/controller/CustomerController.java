package com.loanapplication.loan_origination_system.controller;

import com.loanapplication.loan_origination_system.dto.TopCustomerResponse;
import com.loanapplication.loan_origination_system.service.LoanService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    @Autowired
    private LoanService loanService;

    @GetMapping("/top")
    public List<TopCustomerResponse> topCustomers() {
        return loanService.getTopCustomers();
    }
}
