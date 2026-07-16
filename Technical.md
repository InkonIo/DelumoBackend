# Технический README

## Стек

- Java 21, Spring Boot 4.1 (модульная автоконфигурация — некоторые фичи требуют явных `spring-boot-starter-*`)
- PostgreSQL + Flyway (миграции)
- Spring Security + JWT (jjwt 0.12.6)
- Resend (email, коды подтверждения)
- Springdoc OpenAPI (Swagger UI)
- Конфиг через `.env` (кастомная загрузка в `DelumoApplication`, без сторонних либ)

## Готово (Этап 1 — авторизация)

- [x] Инициализация проекта, Maven, зависимости
- [x] PostgreSQL подключена, Flyway настроен и накатывает миграции
- [x] `.env` + `application.properties`, ничего не хардкожено
- [x] Сущности: `User` (роли USER/ADMIN), `VerificationCode`
- [x] JWT: генерация access/refresh токенов, фильтр аутентификации
- [x] Spring Security: JWT stateless, роли, CORS открыт
- [x] Auth API:
  - `POST /api/auth/register`
  - `POST /api/auth/login`
  - `POST /api/auth/forgot-password` (шлёт 6-значный код на почту через Resend)
  - `POST /api/auth/reset-password`
- [x] Global exception handler (валидация, бизнес-ошибки)
- [x] Swagger UI (`/swagger-ui.html`)
- [x] Чистое консольное логирование запросов (метод, путь, статус, время) — как в дев-режиме Next.js

## Структура backend

```
com.lumo.delumo
├── config          — SecurityConfig, CorsConfig
├── controller       — AuthController
├── dto              — AuthDtos
├── entity           — User, VerificationCode, Role, VerificationType
├── exception        — GlobalExceptionHandler
├── logging          — RequestLoggingFilter
├── repository       — UserRepository, VerificationCodeRepository
├── security         — JwtService, JwtAuthFilter
└── service          — AuthService, EmailService
```

## Локальный запуск

1. Поднять PostgreSQL локально, создать БД `delumo`
2. Создать `.env` в корне (см. `.env.example`)
3. `mvn spring-boot:run`
4. Swagger: `http://localhost:8080/swagger-ui.html`

## Дальше — Этап 2 (платежи)

- [ ] Сущности `payment_rule` (шаблон повтора) и `payment_instance` (конкретные даты)
- [ ] CRUD для `payment_rule`
- [ ] Джоба генерации `payment_instance` на 2 месяца вперёд
- [ ] Эндпоинты списка платежей по категориям, смены статуса (paid/pending)

## Потом — Этап 3+

- Календарь платежей
- Расчёт "можно безопасно потратить" (резервирование)
- "Получил зарплату?"
- Локальные уведомления в мобильном приложении