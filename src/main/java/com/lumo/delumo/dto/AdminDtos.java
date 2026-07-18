package com.lumo.delumo.dto;

import com.lumo.delumo.entity.Role;
import com.lumo.delumo.entity.SubscriptionStatus;

import jakarta.validation.constraints.Email;

import java.time.Instant;
import java.util.UUID;

public class AdminDtos {

    public record UserResponse(
            UUID id,
            String email,
            Role role,
            boolean enabled,
            Instant createdAt
    ) {}

    public record UpdateUserRequest(
            @Email String email,
            Role role,
            Boolean enabled
    ) {}

    public record SetTrialRequest(int days) {}

    public record SubscriptionInfo(
            SubscriptionStatus status,
            Instant trialEndsAt,
            Integer customTrialDays
    ) {}
}