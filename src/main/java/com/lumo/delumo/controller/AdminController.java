package com.lumo.delumo.controller;

import com.lumo.delumo.dto.AdminDtos.*;
import com.lumo.delumo.service.AdminSubscriptionService;
import com.lumo.delumo.service.AdminUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminController {

    private final AdminUserService adminUserService;
    private final AdminSubscriptionService adminSubscriptionService;

    @GetMapping
    public ResponseEntity<List<UserResponse>> listUsers() {
        return ResponseEntity.ok(adminUserService.listUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable UUID id) {
        return ResponseEntity.ok(adminUserService.getUser(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable UUID id, @Valid @RequestBody UpdateUserRequest request
    ) {
        return ResponseEntity.ok(adminUserService.updateUser(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        adminUserService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/trial")
    public ResponseEntity<Void> setUserTrial(@PathVariable UUID id, @RequestBody SetTrialRequest request) {
        adminSubscriptionService.setUserTrial(id, request.days());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/trial")
    public ResponseEntity<Void> resetUserTrial(@PathVariable UUID id) {
        adminSubscriptionService.resetUserTrial(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/subscription")
    public ResponseEntity<SubscriptionInfo> getUserSubscription(@PathVariable UUID id) {
        var sub = adminSubscriptionService.getUserSubscription(id);
        return ResponseEntity.ok(new SubscriptionInfo(sub.getStatus(), sub.getTrialEndsAt(), sub.getCustomTrialDays()));
    }
}
