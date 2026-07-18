package com.lumo.delumo.service;

import com.lumo.delumo.dto.DashboardDtos.*;
import com.lumo.delumo.entity.*;
import com.lumo.delumo.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final int RESERVE_HORIZON_DAYS = 30;

    private final UserRepository userRepository;
    private final UserBalanceRepository balanceRepository;
    private final IncomeEventRepository incomeRepository;
    private final PaymentInstanceRepository instanceRepository;

    private UUID currentUserId() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"))
                .getId();
    }

    public BigDecimal setBalance(BigDecimal amount) {
        UUID userId = currentUserId();
        UserBalance balance = balanceRepository.findById(userId)
                .orElse(UserBalance.builder().userId(userId).amount(BigDecimal.ZERO).build());

        balance.setAmount(amount);
        balance.setUpdatedAt(Instant.now());
        balanceRepository.save(balance);
        return balance.getAmount();
    }

    public BigDecimal addIncome(BigDecimal amount, String note) {
        UUID userId = currentUserId();

        IncomeEvent event = IncomeEvent.builder()
                .userId(userId)
                .amount(amount)
                .note(note)
                .build();
        incomeRepository.save(event);

        UserBalance balance = balanceRepository.findById(userId)
                .orElse(UserBalance.builder().userId(userId).amount(BigDecimal.ZERO).build());

        balance.setAmount(balance.getAmount().add(amount));
        balance.setUpdatedAt(Instant.now());
        balanceRepository.save(balance);

        return balance.getAmount();
    }

    public SummaryResponse getSummary() {
        UUID userId = currentUserId();

        BigDecimal balance = balanceRepository.findById(userId)
                .map(UserBalance::getAmount)
                .orElse(BigDecimal.ZERO);

        LocalDate today = LocalDate.now();
        LocalDate horizon = today.plusDays(RESERVE_HORIZON_DAYS);

        List<PaymentInstance> pendingInWindow = instanceRepository
                .findByUserIdAndDueDateBetweenOrderByDueDateAsc(userId, today, horizon)
                .stream()
                .filter(i -> i.getStatus() == PaymentStatus.PENDING)
                .toList();

        BigDecimal reserved = pendingInWindow.stream()
                .map(PaymentInstance::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal safeToSpend = balance.subtract(reserved);

        NextPaymentInfo nextPayment = pendingInWindow.stream()
                .findFirst()
                .map(i -> new NextPaymentInfo(
                        i.getId(), i.getName(), i.getAmount(), i.getDueDate(),
                        balance.compareTo(i.getAmount()) >= 0
                ))
                .orElse(null);

        return new SummaryResponse(balance, reserved, safeToSpend, nextPayment);
    }
}