package com.lumo.delumo.service;

import com.lumo.delumo.entity.*;
import com.lumo.delumo.repository.PaymentInstanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentInstanceGenerator {

    private static final int MONTHS_AHEAD = 2;

    private final PaymentInstanceRepository instanceRepository;

    public void generate(PaymentRule rule) {
        List<PaymentInstance> toCreate = new ArrayList<>();
        LocalDate horizon = LocalDate.now().plusMonths(MONTHS_AHEAD);

        if (rule.getRepeatType() == RepeatType.NONE) {
            if (!instanceRepository.existsByRuleIdAndDueDate(rule.getId(), rule.getStartDate())) {
                toCreate.add(buildInstance(rule, rule.getStartDate()));
            }
        } else if (rule.getRepeatType() == RepeatType.MONTHLY) {
            LocalDate cursor = firstMonthlyOccurrence(rule);
            while (!cursor.isAfter(horizon)) {
                if (!instanceRepository.existsByRuleIdAndDueDate(rule.getId(), cursor)) {
                    toCreate.add(buildInstance(rule, cursor));
                }
                cursor = cursor.plusMonths(1);
            }
        } else if (rule.getRepeatType() == RepeatType.WEEKLY) {
            LocalDate cursor = rule.getStartDate();
            while (cursor.isBefore(LocalDate.now())) {
                cursor = cursor.plusWeeks(1);
            }
            while (!cursor.isAfter(horizon)) {
                if (!instanceRepository.existsByRuleIdAndDueDate(rule.getId(), cursor)) {
                    toCreate.add(buildInstance(rule, cursor));
                }
                cursor = cursor.plusWeeks(1);
            }
        }

        if (!toCreate.isEmpty()) {
            instanceRepository.saveAll(toCreate);
        }
    }

    private LocalDate firstMonthlyOccurrence(PaymentRule rule) {
    int day = rule.getRepeatDay() != null ? rule.getRepeatDay() : rule.getStartDate().getDayOfMonth();
    LocalDate today = LocalDate.now();

    LocalDate candidate = rule.getStartDate()
            .withDayOfMonth(Math.min(day, rule.getStartDate().lengthOfMonth()));

    if (candidate.isBefore(rule.getStartDate())) {
        candidate = candidate.plusMonths(1)
                .withDayOfMonth(Math.min(day, candidate.plusMonths(1).lengthOfMonth()));
    }

    while (candidate.isBefore(today)) {
        candidate = candidate.plusMonths(1);
        candidate = candidate.withDayOfMonth(Math.min(day, candidate.lengthOfMonth()));
    }

    return candidate;
}

    private PaymentInstance buildInstance(PaymentRule rule, LocalDate dueDate) {
        return PaymentInstance.builder()
                .ruleId(rule.getId())
                .userId(rule.getUserId())
                .name(rule.getName())
                .amount(rule.getAmount())
                .categoryId(rule.getCategoryId())
                .dueDate(dueDate)
                .status(PaymentStatus.PENDING)
                .build();
    }
}