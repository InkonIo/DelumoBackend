package com.lumo.delumo.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class OpenAiClient {

    private final RestClient restClient;
    private final String model;
    private final ObjectMapper mapper = new ObjectMapper();

    public OpenAiClient(
            @Value("${openai.api-key}") String apiKey,
            @Value("${openai.model}") String model
    ) {
        this.model = model;
        this.restClient = RestClient.builder()
                .baseUrl("https://api.openai.com/v1")
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .build();
    }

    public String extractPaymentsJson(String userText, String existingCategoriesCsv, String todayIso) {
        String systemPrompt = """
                Ты помощник, который извлекает из текста пользователя список регулярных или разовых платежей.
                Сегодняшняя дата: %s.
                Существующие категории пользователя: %s.
                Если платёж подходит под существующую категорию — используй её название точь-в-точь.
                Если не подходит ни одна — придумай короткое новое название категории на русском.
                Верни СТРОГО JSON без markdown, по схеме:
                {"payments": [{"name": string, "amount": number, "categoryName": string, "repeatType": "NONE"|"MONTHLY"|"WEEKLY", "repeatDay": number|null, "startDate": "YYYY-MM-DD"}]}
                repeatDay — число дня месяца (1-31) для MONTHLY, или null для NONE/WEEKLY.
                startDate — ближайшая дата этого платежа считая от сегодня, в формате YYYY-MM-DD.
                """.formatted(todayIso, existingCategoriesCsv);

        Map<String, Object> body = Map.of(
                "model", model,
                "messages", new Object[]{
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userText)
                },
                "response_format", Map.of("type", "json_object"),
                "temperature", 0
        );

        String rawResponse = restClient.post()
                .uri("/chat/completions")
                .body(body)
                .retrieve()
                .body(String.class);

        try {
            JsonNode root = mapper.readTree(rawResponse);
            return root.path("choices").get(0).path("message").path("content").asText();
        } catch (Exception e) {
            throw new IllegalStateException("Не удалось разобрать ответ OpenAI: " + e.getMessage() + " | raw: " + rawResponse);
        }
    }
}