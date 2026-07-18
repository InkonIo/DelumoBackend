package com.lumo.delumo.repository;

import com.lumo.delumo.entity.UserBalance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserBalanceRepository extends JpaRepository<UserBalance, UUID> {
}