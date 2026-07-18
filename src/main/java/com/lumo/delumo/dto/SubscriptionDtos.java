package com.lumo.delumo.dto;

import com.lumo.delumo.entity.SubscriptionStatus;

import java.time.Instant;

public class SubscriptionDtos {

    public record SubscriptionResponse(
            SubscriptionStatus status,
            Instant trialEndsAt,
            Instant currentPeriodEnd,
            boolean isActive
    ) {}
}