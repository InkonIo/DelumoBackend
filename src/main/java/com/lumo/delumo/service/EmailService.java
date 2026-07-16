package com.lumo.delumo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class EmailService {

    private final RestClient restClient;
    private final String from;

    public EmailService(
            @Value("${resend.api-key}") String apiKey,
            @Value("${resend.from}") String from
    ) {
        this.from = from;
        this.restClient = RestClient.builder()
                .baseUrl("https://api.resend.com")
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .build();
    }

    public void sendVerificationCode(String toEmail, String code) {
        restClient.post()
                .uri("/emails")
                .body(Map.of(
                        "from", from,
                        "to", toEmail,
                        "subject", "Код подтверждения",
                        "html", "<p>Ваш код: <b>" + code + "</b>. Действителен 10 минут.</p>"
                ))
                .retrieve()
                .toBodilessEntity();
    }
}