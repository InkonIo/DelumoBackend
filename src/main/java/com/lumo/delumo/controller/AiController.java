package com.lumo.delumo.controller;

import com.lumo.delumo.dto.AiDtos.*;
import com.lumo.delumo.service.AiPaymentParsingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiPaymentParsingService aiPaymentParsingService;

    @PostMapping("/parse-payments")
    public ResponseEntity<ParseResponse> parsePayments(@Valid @RequestBody ParseRequest request) {
        return ResponseEntity.ok(aiPaymentParsingService.parseAndCreate(request.text()));
    }
}