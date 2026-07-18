package com.lumo.delumo.service;

import com.lumo.delumo.dto.PaymentDtos.*;
import com.lumo.delumo.entity.*;
import com.lumo.delumo.repository.PaymentInstanceRepository;
import com.lumo.delumo.repository.PaymentRuleRepository;
import com.lumo.delumo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRuleRepository ruleRepository;
    private final PaymentInstanceRepository instanceRepository;
    private final PaymentInstanceGenerator generator;
    private final UserRepository userRepository;

    public UUID currentUserId() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"))
                .getId();
    }

    public RuleResponse createRule(CreateRuleRequest request) {
        PaymentRule rule = PaymentRule.builder()
                .userId(currentUserId())
                .name(request.name())
                .amount(request.amount())
                .categoryId(request.categoryId())
                .repeatType(request.repeatType())
                .repeatDay(request.repeatDay())
                .startDate(request.startDate())
                .reminderOffset(request.reminderOffset() != null ? request.reminderOffset() : ReminderOffset.ONE_DAY)
                .build();

        ruleRepository.save(rule);
        generator.generate(rule);

        return RuleResponse.from(rule);
    }

    public List<RuleResponse> listRules() {
        return ruleRepository.findByUserId(currentUserId())
                .stream().map(RuleResponse::from).collect(Collectors.toList());
    }

    public void deactivateRule(UUID ruleId) {
        PaymentRule rule = ruleRepository.findById(ruleId)
                .orElseThrow(() -> new IllegalArgumentException("Правило не найдено"));

        if (!rule.getUserId().equals(currentUserId())) {
            throw new IllegalArgumentException("Нет доступа");
        }

        rule.setActive(false);
        ruleRepository.save(rule);
    }

    public List<InstanceResponse> listInstances(LocalDate from, LocalDate to) {
        return instanceRepository
                .findByUserIdAndDueDateBetweenOrderByDueDateAsc(currentUserId(), from, to)
                .stream().map(InstanceResponse::from).collect(Collectors.toList());
    }

    public InstanceResponse updateStatus(UUID instanceId, PaymentStatus status) {
        PaymentInstance instance = instanceRepository.findById(instanceId)
                .orElseThrow(() -> new IllegalArgumentException("Платёж не найден"));

        if (!instance.getUserId().equals(currentUserId())) {
            throw new IllegalArgumentException("Нет доступа");
        }

        instance.setStatus(status);
        instanceRepository.save(instance);
        return InstanceResponse.from(instance);
    }

    @Scheduled(cron = "0 0 3 * * *")
    public void regenerateAllInstances() {
        ruleRepository.findByActiveTrue().forEach(generator::generate);
    }
}