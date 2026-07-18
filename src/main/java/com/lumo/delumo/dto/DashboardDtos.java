package com.lumo.delumo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class DashboardDtos {

    public record SetBalanceRequest(@NotNull @PositiveOrZero BigDecimal amount) {}

    public record AddIncomeRequest(@NotNull BigDecimal amount, String note) {}

    public record NextPaymentInfo(
            UUID id,
            String name,
            BigDecimal amount,
            LocalDate dueDate,
            boolean enoughMoney
    ) {}

    public record SummaryResponse(
            BigDecimal balance,
            BigDecimal reserved,
            BigDecimal safeToSpend,
            NextPaymentInfo nextPayment
    ) {}
}