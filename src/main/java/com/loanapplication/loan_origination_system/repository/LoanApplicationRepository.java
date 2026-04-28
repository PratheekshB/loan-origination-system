package com.loanapplication.loan_origination_system.repository;

import com.loanapplication.loan_origination_system.domain.LoanStatus;
import com.loanapplication.loan_origination_system.dto.StatusCountRow;
import com.loanapplication.loan_origination_system.dto.TopCustomerResponse;
import com.loanapplication.loan_origination_system.entity.LoanApplication;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {

    Page<LoanApplication> findByApplicationStatus(LoanStatus applicationStatus, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from LoanApplication l where l.applicationStatus = :status order by l.createdAt")
    List<LoanApplication> findByStatusForUpdate(LoanStatus status, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from LoanApplication l left join fetch l.assignedAgent a left join fetch a.manager where l.loanId = :loanId")
    Optional<LoanApplication> findByLoanIdForUpdate(Long loanId);

    @Query("select new com.loanapplication.loan_origination_system.dto.StatusCountRow(l.applicationStatus, count(l)) "
            + "from LoanApplication l group by l.applicationStatus")
    List<StatusCountRow> countByStatus();

    List<LoanApplication> findByAssignedAgentId(Long agentId);

    @Query("select new com.loanapplication.loan_origination_system.dto.TopCustomerResponse("
            + "l.customerPhone, count(l)) "
            + "from LoanApplication l "
            + "where l.applicationStatus in (com.loanapplication.loan_origination_system.domain.LoanStatus.APPROVED_BY_SYSTEM, "
            + "com.loanapplication.loan_origination_system.domain.LoanStatus.APPROVED_BY_AGENT) "
            + "group by l.customerPhone order by count(l) desc, l.customerPhone asc")
    List<TopCustomerResponse> findTopApprovedCustomers(Pageable pageable);
}
