package com.lumo.delumo.repository;

import com.lumo.delumo.entity.PaymentRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PaymentRuleRepository extends JpaRepository<PaymentRule, UUID> {
    List<PaymentRule> findByUserId(UUID userId);
    List<PaymentRule> findByActiveTrue();
}