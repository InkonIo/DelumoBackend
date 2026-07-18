package com.lumo.delumo.controller;

import com.lumo.delumo.dto.AdminDtos.SetTrialRequest;
import com.lumo.delumo.service.AdminSubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/settings")
@RequiredArgsConstructor
public class AdminSettingsController {

    private final AdminSubscriptionService adminSubscriptionService;

    @PutMapping("/trial-days")
    public ResponseEntity<Void> setGlobalTrial(@RequestBody SetTrialRequest request) {
        adminSubscriptionService.setGlobalTrialDays(request.days());
        return ResponseEntity.ok().build();
    }
}