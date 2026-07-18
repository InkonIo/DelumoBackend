package com.lumo.delumo.dto;

import com.lumo.delumo.entity.RepeatType;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class AiDtos {

    public record ParseRequest(@NotBlank String text) {}

    public record ParsedPayment(
            String name,
            BigDecimal amount,
            String categoryName,
            RepeatType repeatType,
            Integer repeatDay,
            LocalDate startDate
    ) {}

    public record CreatedPaymentInfo(
            UUID ruleId,
            String name,
            BigDecimal amount,
            String categoryName,
            boolean newCategory
    ) {}

    public record ParseResponse(List<CreatedPaymentInfo> created) {}
}