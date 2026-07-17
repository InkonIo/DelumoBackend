package com.lumo.delumo.repository;

import com.lumo.delumo.entity.PaymentInstance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface PaymentInstanceRepository extends JpaRepository<PaymentInstance, UUID> {

    List<PaymentInstance> findByUserIdAndDueDateBetweenOrderByDueDateAsc(
            UUID userId, LocalDate from, LocalDate to);

    List<PaymentInstance> findByRuleIdOrderByDueDateDesc(UUID ruleId);

    boolean existsByRuleIdAndDueDate(UUID ruleId, LocalDate dueDate);
}