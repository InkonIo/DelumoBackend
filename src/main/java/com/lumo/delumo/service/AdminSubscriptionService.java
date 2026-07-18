package com.lumo.delumo.service;

import com.lumo.delumo.entity.Subscription;
import com.lumo.delumo.entity.SubscriptionStatus;
import com.lumo.delumo.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminSubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final SettingsService settingsService;

    // Персональный триал юзеру — приоритетнее глобального навсегда, пока не сбросят
    public void setUserTrial(UUID userId, int days) {
        Subscription sub = subscriptionRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Подписка не найдена"));

        sub.setCustomTrialDays(days);
        sub.setTrialEndsAt(sub.getCreatedAt().plus(days, ChronoUnit.DAYS));
        sub.setStatus(SubscriptionStatus.TRIAL);
        subscriptionRepository.save(sub);
    }

    // Сбросить персональный override — юзер возвращается на глобальный дефолт
    public void resetUserTrial(UUID userId) {
        Subscription sub = subscriptionRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Подписка не найдена"));

        sub.setCustomTrialDays(null);
        int globalDays = settingsService.getDefaultTrialDays();
        sub.setTrialEndsAt(sub.getCreatedAt().plus(globalDays, ChronoUnit.DAYS));
        sub.setStatus(SubscriptionStatus.TRIAL);
        subscriptionRepository.save(sub);
    }

    // Глобальный дефолт — применяется ко всем, у кого НЕТ персонального override
    public void setGlobalTrialDays(int days) {
        settingsService.setDefaultTrialDays(days);

        List<Subscription> affected = subscriptionRepository.findAll().stream()
                .filter(s -> s.getCustomTrialDays() == null)
                .filter(s -> s.getStatus() == SubscriptionStatus.TRIAL)
                .toList();

        for (Subscription sub : affected) {
            sub.setTrialEndsAt(sub.getCreatedAt().plus(days, ChronoUnit.DAYS));
        }
        subscriptionRepository.saveAll(affected);
    }

    public Subscription getUserSubscription(UUID userId) {
        return subscriptionRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Подписка не найдена"));
    }
}