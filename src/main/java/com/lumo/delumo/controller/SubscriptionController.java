package com.lumo.delumo.controller;

import com.lumo.delumo.dto.SubscriptionDtos.SubscriptionResponse;
import com.lumo.delumo.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/subscription")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @GetMapping("/status")
    public ResponseEntity<SubscriptionResponse> status() {
        return ResponseEntity.ok(subscriptionService.getStatus());
    }

    // TODO: @PostMapping("/webhook") — приём событий от RevenueCat,
    // когда подключим оплату. Пока не трогаем.
}