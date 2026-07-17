package com.lumo.delumo.controller;

import com.lumo.delumo.dto.PaymentDtos.*;
import com.lumo.delumo.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/rules")
    public ResponseEntity<RuleResponse> createRule(@Valid @RequestBody CreateRuleRequest request) {
        return ResponseEntity.ok(paymentService.createRule(request));
    }

    @GetMapping("/rules")
    public ResponseEntity<List<RuleResponse>> listRules() {
        return ResponseEntity.ok(paymentService.listRules());
    }

    @DeleteMapping("/rules/{id}")
    public ResponseEntity<Void> deactivateRule(@PathVariable UUID id) {
        paymentService.deactivateRule(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/instances")
    public ResponseEntity<List<InstanceResponse>> listInstances(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return ResponseEntity.ok(paymentService.listInstances(from, to));
    }

    @PatchMapping("/instances/{id}/status")
    public ResponseEntity<InstanceResponse> updateStatus(
            @PathVariable UUID id, @Valid @RequestBody UpdateStatusRequest request
    ) {
        return ResponseEntity.ok(paymentService.updateStatus(id, request.status()));
    }
}