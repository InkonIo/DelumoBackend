package com.lumo.delumo.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lumo.delumo.dto.AiDtos.*;
import com.lumo.delumo.entity.*;
import com.lumo.delumo.repository.CategoryRepository;
import com.lumo.delumo.repository.PaymentRuleRepository;
import com.lumo.delumo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AiPaymentParsingService {

    private final OpenAiClient openAiClient;
    private final CategoryRepository categoryRepository;
    private final PaymentRuleRepository ruleRepository;
    private final PaymentInstanceGenerator generator;
    private final UserRepository userRepository;
    private final ObjectMapper mapper = new ObjectMapper();

    private UUID currentUserId() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"))
                .getId();
    }

    public ParseResponse parseAndCreate(String text) {
        UUID userId = currentUserId();

        List<Category> existing = categoryRepository.findByUserId(userId);
        String existingCsv = existing.isEmpty()
                ? "нет"
                : existing.stream().map(Category::getName).collect(Collectors.joining(", "));

        String json = openAiClient.extractPaymentsJson(text, existingCsv, LocalDate.now().toString());

        List<ParsedPayment> parsed = parseJson(json);
        List<CreatedPaymentInfo> result = new ArrayList<>();

        for (ParsedPayment p : parsed) {
            Category category = existing.stream()
                    .filter(c -> c.getName().equalsIgnoreCase(p.categoryName()))
                    .findFirst()
                    .orElse(null);

            boolean isNew = category == null;
            if (isNew) {
                category = Category.builder()
                        .userId(userId)
                        .name(p.categoryName())
                        .build();
                categoryRepository.save(category);
                existing.add(category);
            }

            PaymentRule rule = PaymentRule.builder()
                    .userId(userId)
                    .name(p.name())
                    .amount(p.amount())
                    .categoryId(category.getId())
                    .repeatType(p.repeatType())
                    .repeatDay(p.repeatDay())
                    .startDate(p.startDate())
                    .reminderOffset(ReminderOffset.ONE_DAY)
                    .build();

            ruleRepository.save(rule);
            generator.generate(rule);

            result.add(new CreatedPaymentInfo(rule.getId(), rule.getName(), rule.getAmount(), category.getName(), isNew));
        }

        return new ParseResponse(result);
    }

    @SuppressWarnings("unchecked")
    private List<ParsedPayment> parseJson(String json) {
        try {
            JsonNode root = mapper.readTree(json);
            JsonNode paymentsNode = root.path("payments");
            List<ParsedPayment> list = new ArrayList<>();

            for (JsonNode node : paymentsNode) {
                list.add(new ParsedPayment(
                        node.path("name").asText(),
                        node.path("amount").decimalValue(),
                        node.path("categoryName").asText(),
                        RepeatType.valueOf(node.path("repeatType").asText()),
                        node.path("repeatDay").isNull() ? null : node.path("repeatDay").asInt(),
                        LocalDate.parse(node.path("startDate").asText())
                ));
            }
            return list;
        } catch (Exception e) {
            throw new IllegalArgumentException("Не удалось разобрать ответ AI: " + e.getMessage());
        }
    }
}