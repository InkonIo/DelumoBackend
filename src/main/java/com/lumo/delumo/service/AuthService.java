package com.lumo.delumo.service;

import com.lumo.delumo.dto.AuthDtos.*;
import com.lumo.delumo.entity.*;
import com.lumo.delumo.repository.SubscriptionRepository;
import com.lumo.delumo.repository.UserRepository;
import com.lumo.delumo.repository.VerificationCodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import com.lumo.delumo.security.JwtService;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final VerificationCodeRepository codeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;
    private final SubscriptionRepository subscriptionRepository;
    private final SettingsService settingsService;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email уже зарегистрирован");
        }

        User user = User.builder()
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .enabled(true)
                .build();

        userRepository.save(user);

        int trialDays = settingsService.getDefaultTrialDays();

        Subscription subscription = Subscription.builder()
                .userId(user.getId())
                .status(SubscriptionStatus.TRIAL)
                .trialEndsAt(Instant.now().plus(trialDays, ChronoUnit.DAYS))
                .build();

        subscriptionRepository.save(subscription);

        return buildTokens(user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Неверный email или пароль"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Неверный email или пароль");
        }

        return buildTokens(user);
    }

    public void forgotPassword(ForgotPasswordRequest request) {
        userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        String code = String.valueOf((int) (Math.random() * 900000) + 100000);

        VerificationCode vc = VerificationCode.builder()
                .email(request.email())
                .code(code)
                .type(VerificationType.RESET_PASSWORD)
                .used(false)
                .expiresAt(Instant.now().plus(10, ChronoUnit.MINUTES))
                .build();

        codeRepository.save(vc);
        emailService.sendVerificationCode(request.email(), code);
    }

    public void resetPassword(ResetPasswordRequest request) {
        VerificationCode vc = codeRepository
                .findTopByEmailAndTypeAndUsedFalseOrderByCreatedAtDesc(
                        request.email(), VerificationType.RESET_PASSWORD)
                .orElseThrow(() -> new IllegalArgumentException("Код не найден"));

        if (vc.isUsed() || vc.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Код истёк или уже использован");
        }
        if (!vc.getCode().equals(request.code())) {
            throw new IllegalArgumentException("Неверный код");
        }

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        vc.setUsed(true);
        codeRepository.save(vc);
    }

    private AuthResponse buildTokens(User user) {
        String access = jwtService.generateAccessToken(user.getEmail(), user.getRole().name());
        String refresh = jwtService.generateRefreshToken(user.getEmail(), user.getRole().name());
        return new AuthResponse(access, refresh);
    }

    public AuthResponse refresh(String refreshToken) {
    if (!jwtService.isValid(refreshToken) || !"refresh".equals(jwtService.extractType(refreshToken))) {
        throw new IllegalArgumentException("Невалидный refresh token");
    }

    String email = jwtService.extractEmail(refreshToken);
    User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

    return buildTokens(user);
}
}