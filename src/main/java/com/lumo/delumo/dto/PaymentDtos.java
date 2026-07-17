package com.lumo.delumo.dto;

import com.lumo.delumo.entity.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class PaymentDtos {

    public record CreateRuleRequest(
            @NotBlank String name,
            @NotNull @Positive BigDecimal amount,
            @NotNull PaymentCategory category,
            @NotNull RepeatType repeatType,
            Integer repeatDay,
            @NotNull LocalDate startDate,
            ReminderOffset reminderOffset
    ) {}

    public record RuleResponse(
            UUID id,
            String name,
            BigDecimal amount,
            PaymentCategory category,
            RepeatType repeatType,
            Integer repeatDay,
            LocalDate startDate,
            ReminderOffset reminderOffset,
            boolean active
    ) {
        public static RuleResponse from(PaymentRule r) {
            return new RuleResponse(
                    r.getId(), r.getName(), r.getAmount(), r.getCategory(),
                    r.getRepeatType(), r.getRepeatDay(), r.getStartDate(),
                    r.getReminderOffset(), r.isActive()
            );
        }
    }

    public record InstanceResponse(
            UUID id,
            UUID ruleId,
            String name,
            BigDecimal amount,
            PaymentCategory category,
            LocalDate dueDate,
            PaymentStatus status
    ) {
        public static InstanceResponse from(PaymentInstance i) {
            return new InstanceResponse(
                    i.getId(), i.getRuleId(), i.getName(), i.getAmount(),
                    i.getCategory(), i.getDueDate(), i.getStatus()
            );
        }
    }

    public record UpdateStatusRequest(@NotNull PaymentStatus status) {}
}