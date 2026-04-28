package com.loanapplication.loan_origination_system.repository;

import com.loanapplication.loan_origination_system.entity.Agent;

import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;

public interface AgentRepository extends JpaRepository<Agent, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Agent a where a.available = true order by a.id")
    java.util.List<Agent> findAvailableForUpdate(Pageable pageable);

    default Optional<Agent> findFirstAvailableForUpdate() {
        return findAvailableForUpdate(Pageable.ofSize(1)).stream().findFirst();
    }
}
