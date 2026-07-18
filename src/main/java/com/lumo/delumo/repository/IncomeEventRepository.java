package com.lumo.delumo.repository;

import com.lumo.delumo.entity.IncomeEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface IncomeEventRepository extends JpaRepository<IncomeEvent, UUID> {
    List<IncomeEvent> findByUserIdOrderByCreatedAtDesc(UUID userId);
}