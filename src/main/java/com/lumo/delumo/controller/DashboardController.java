package com.lumo.delumo.controller;

import com.lumo.delumo.dto.DashboardDtos.*;
import com.lumo.delumo.service.DashboardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @PutMapping("/balance")
    public ResponseEntity<BigDecimal> setBalance(@Valid @RequestBody SetBalanceRequest request) {
        return ResponseEntity.ok(dashboardService.setBalance(request.amount()));
    }

    @PostMapping("/income")
    public ResponseEntity<BigDecimal> addIncome(@Valid @RequestBody AddIncomeRequest request) {
        return ResponseEntity.ok(dashboardService.addIncome(request.amount(), request.note()));
    }

    @GetMapping("/summary")
    public ResponseEntity<SummaryResponse> summary() {
        return ResponseEntity.ok(dashboardService.getSummary());
    }
}