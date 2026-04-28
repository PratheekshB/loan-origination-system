package com.loanapplication.loan_origination_system.dto;

import java.util.Map;

public record StatusCountResponse(Map<String, Long> counts) {
}
