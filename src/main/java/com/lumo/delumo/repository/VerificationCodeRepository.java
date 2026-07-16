package com.lumo.delumo.repository;

import com.lumo.delumo.entity.VerificationCode;
import com.lumo.delumo.entity.VerificationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface VerificationCodeRepository extends JpaRepository<VerificationCode, UUID> {
    Optional<VerificationCode> findTopByEmailAndTypeAndUsedFalseOrderByCreatedAtDesc(
            String email, VerificationType type);
}