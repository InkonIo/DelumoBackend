# Технический README

## Стек

- Java 21, Spring Boot 4.1 (модульная автоконфигурация — некоторые фичи требуют явных `spring-boot-starter-*`)
- PostgreSQL + Flyway (миграции)
- Spring Security + JWT (jjwt 0.12.6)
- Resend (email, коды подтверждения)
- OpenAI API (`gpt-4o-mini`) — парсинг платежей из текста
- Springdoc OpenAPI (Swagger UI)
- Конфиг через `.env` (кастомная загрузка в `DelumoApplication`, без сторонних либ)

---

<div align="center">

# 18 июля

</div>

За сессию 18 июля бэкенд дошёл от одной авторизации до полноценного MVP: платежи, категории, расчёт "можно потратить", AI-парсинг, триал и админка. Ниже — полное описание того, что сделано и как это устроено.

## База данных (миграции V1–V6)

**V1 — авторизация**
- `users` (id, email, password_hash, role, enabled, created_at)
- `verification_codes` (email, code, type, used, expires_at) — коды на почту (сброс пароля)

**V2 — платежи**
- `payment_rule` — шаблон платежа: name, amount, category_id, repeat_type (NONE/MONTHLY/WEEKLY), repeat_day, start_date, reminder_offset, active
- `payment_instance` — конкретная дата списания: rule_id, name, amount, category_id, due_date, status (PENDING/PAID/OVERDUE)

**V3 — категории**
- `category` (id, user_id, name, icon, color)
- `payment_rule`/`payment_instance` получили `category_id`, старый enum-столбец `category` убран

**V4 — баланс и доход**
- `user_balance` (user_id PK, amount, updated_at) — текущий баланс на карте, юзер вводит вручную
- `income_event` (id, user_id, amount, note, created_at) — лог поступлений (зарплата и т.д.), при добавлении прибавляется к балансу

**V5 — подписка**
- `subscription` (user_id PK, status: TRIAL/ACTIVE/EXPIRED/CANCELED, trial_ends_at, current_period_end)

**V6 — триал-настройки**
- `app_setting` (key, value) — глобальные настройки приложения, сейчас там `default_trial_days`
- `subscription.custom_trial_days` — персональный override триала по юзеру (если задан — приоритетнее глобального)

## Структура backend

```
com.lumo.delumo
├── config          — SecurityConfig, CorsConfig
├── controller       — AuthController, PaymentController, CategoryController,
│                      DashboardController, AiController, SubscriptionController,
│                      AdminController, AdminSettingsController
├── dto              — AuthDtos, PaymentDtos, CategoryDtos, DashboardDtos,
│                      AiDtos, SubscriptionDtos, AdminDtos
├── entity           — User, Role, VerificationCode, VerificationType,
│                      PaymentRule, PaymentInstance, RepeatType, ReminderOffset, PaymentStatus,
│                      Category, UserBalance, IncomeEvent,
│                      Subscription, SubscriptionStatus, AppSetting
├── exception        — GlobalExceptionHandler (логирует необработанные исключения)
├── logging          — RequestLoggingFilter (чистый вывод: METHOD /path STATUS in Nms)
├── repository       — по одному на каждую entity
├── security         — JwtService, JwtAuthFilter
└── service          — AuthService, EmailService, PaymentService, PaymentInstanceGenerator,
                        CategoryService, DashboardService, OpenAiClient, AiPaymentParsingService,
                        SubscriptionService, SettingsService, AdminUserService, AdminSubscriptionService
```

## API целиком

### Auth (`/api/auth`)
- `POST /register` — регистрация, сразу создаёт подписку со статусом TRIAL
- `POST /login`
- `POST /forgot-password` — шлёт 6-значный код на почту (Resend)
- `POST /reset-password`

### Платежи (`/api/payments`)
- `POST /rules` — создать правило платежа, сразу генерирует инстансы на 2 месяца вперёд
- `GET /rules` — список правил юзера
- `DELETE /rules/{id}` — деактивировать правило
- `GET /instances?from=&to=` — список конкретных платежей за период
- `PATCH /instances/{id}/status` — отметить paid/pending/overdue

Генерация дат — `PaymentInstanceGenerator`: для MONTHLY считает ближайшее совпадение с `repeat_day` начиная от `start_date`, для WEEKLY — каждые 7 дней, для NONE — один разовый инстанс. Фоновый шедулер (`@Scheduled(cron = "0 0 3 * * *")`) раз в сутки досоздаёт инстансы для всех активных правил, чтобы горизонт в 2 месяца не иссякал.

### Категории (`/api/categories`)
- `POST /` — создать (name, icon, color)
- `GET /` — список
- `DELETE /{id}`

### Dashboard / "можно безопасно потратить" (`/api/dashboard`)
- `PUT /balance` — задать текущий баланс на карте
- `POST /income` — залогировать поступление (прибавляется к балансу)
- `GET /summary` — отдаёт `{balance, reserved, safeToSpend, nextPayment}`

Резерв считается по pending-платежам в ближайшие **30 дней** (скользящее окно, не привязано к зарплатному циклу — сознательное упрощение для первой версии).

### AI-парсинг (`/api/ai`)
- `POST /parse-payments` — принимает `{text}`, шлёт в OpenAI (`gpt-4o-mini`, `response_format: json_object`, `temperature: 0`) вместе со списком существующих категорий юзера, получает структурированный список платежей, создаёт категории (если нужно) и правила платежей тем же кодом, что и ручной ввод

### Подписка (`/api/subscription`)
- `GET /status` — статус (TRIAL/ACTIVE/EXPIRED/CANCELED), `trialEndsAt`, `isActive`

Платёжный шлюз **не подключён** — оставлено в TODO-комментариях в `SubscriptionService`/`SubscriptionController` до появления бюджета на Apple/Google Developer аккаунты. Когда будет готово — сюда встанет RevenueCat + Apple/Google IAP.

### Админка (`/api/admin`)
- `GET /users` — список всех юзеров
- `GET /users/{id}` — один юзер
- `PUT /users/{id}` — редактировать (email, role, enabled)
- `DELETE /users/{id}`
- `GET /users/{id}/subscription` — статус подписки/триала конкретного юзера
- `PUT /users/{id}/trial` — задать персональный триал в днях (приоритетнее глобального)
- `DELETE /users/{id}/trial` — сбросить персональный override, вернуть на глобальный дефолт
- `PUT /settings/trial-days` — задать глобальный дефолт триала для всех новых/безоверрайдных юзеров

Доступ к `/api/admin/**` закрыт `hasRole("ADMIN")` в `SecurityConfig`.

## Технические заметки (грабли Spring Boot 4.1)

Spring Boot 4 модуляризировал автоконфигурацию — некоторые вещи, которые раньше работали "из коробки" при наличии либы в classpath, теперь требуют явного `spring-boot-starter-*`:
- **Flyway** — не работал сам по себе от `flyway-core`, понадобился `spring-boot-starter-flyway`
- **RestClient + Jackson** — Boot 4.1 использует новый Jackson 3 (`tools.jackson.*`) под капотом; `RestClient.body(JsonNode.class)` (старый Jackson 2 тип) не десериализуется — вместо этого получаем `String` через `.body(String.class)` и парсим вручную своим `ObjectMapper` (Jackson 2)

`.env` подгружается вручную в `DelumoApplication.loadEnvFile()` — сторонняя либа `spring-dotenv` не совместима с Boot 4.1, поэтому написан свой минимальный загрузчик через `System.setProperty`.

## Локальный запуск

1. Поднять PostgreSQL локально, создать БД `delumo`
2. Создать `.env` в корне (см. `.env.example`) — понадобятся `DB_*`, `JWT_SECRET`, `RESEND_API_KEY`, `RESEND_FROM`, `OPENAI_API_KEY`
3. `mvn spring-boot:run`
4. Swagger: `http://localhost:8080/swagger-ui/index.html`

## Дальше

- [ ] Мобильное приложение (Expo/RN) — натянуть UI на готовый API
- [ ] Календарь платежей (UI, бэк уже отдаёт нужные данные через `/instances`)
- [ ] Подключить RevenueCat + Apple/Google IAP, когда появится бюджет
- [ ] Локальные уведомления в мобильном приложении