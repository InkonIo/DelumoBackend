package com.lumo.delumo.service;

import com.lumo.delumo.dto.SubscriptionDtos.SubscriptionResponse;
import com.lumo.delumo.entity.Subscription;
import com.lumo.delumo.entity.SubscriptionStatus;
import com.lumo.delumo.repository.SubscriptionRepository;
import com.lumo.delumo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;

    private UUID currentUserId() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"))
                .getId();
    }

    public SubscriptionResponse getStatus() {
        UUID userId = currentUserId();
        Subscription sub = subscriptionRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Подписка не найдена"));

        boolean isActive = switch (sub.getStatus()) {
            case TRIAL -> sub.getTrialEndsAt().isAfter(Instant.now());
            case ACTIVE -> sub.getCurrentPeriodEnd() == null || sub.getCurrentPeriodEnd().isAfter(Instant.now());
            case EXPIRED, CANCELED -> false;
        };

        // Автообновление статуса, если триал истёк, а юзер просто зашёл проверить
        if (sub.getStatus() == SubscriptionStatus.TRIAL && !isActive) {
            sub.setStatus(SubscriptionStatus.EXPIRED);
            subscriptionRepository.save(sub);
        }

        return new SubscriptionResponse(sub.getStatus(), sub.getTrialEndsAt(), sub.getCurrentPeriodEnd(), isActive);
    }

    // TODO: когда подключим RevenueCat/Apple/Google IAP —
    // здесь будет метод activatePaidSubscription(webhook payload),
    // который переводит статус в ACTIVE и проставляет currentPeriodEnd
    // на основе события от платёжного провайдера.
    //
    // TODO: эндпоинт-вебхук для приёма событий от RevenueCat
    // (renewal, cancellation, billing issue) — обновляет Subscription.
}