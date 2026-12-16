# Лабораторная работа №3. Декомпозиция и проектирование микросервисной системы

**Предметная область:** Информационная система по аренде квартир и апартаментов

---

## 1. Описание предметной области

Информационная система по аренде квартир и апартаментов предназначена для арендодателей и арендаторов. Арендодатели публикуют объекты недвижимости (квартиры, апартаменты) с описанием, фотографиями, ценой и календарём доступности. Арендаторы ищут объекты по фильтрам (город, цена, количество комнат, даты), бронируют их на нужные даты и оплачивают проживание. Система автоматически формирует договор аренды, отправляет уведомления обеим сторонам и после завершения проживания позволяет арендатору оставить отзыв. Администратор модерирует объявления и разрешает спорные ситуации. Система должна выдерживать высокую нагрузку на поиск и просмотр объектов (каталог читается в десятки раз чаще, чем оформляется бронь), обеспечивать атомарность бронирования (одни и те же даты не должны быть проданы дважды) и интеграцию с внешним платёжным шлюзом.

---

## 2. Акторы

**Пользователи системы:**

- **Арендатор** — ищет, бронирует и оплачивает жильё, оставляет отзывы.
- **Арендодатель** — публикует и редактирует объявления, управляет календарём доступности, подтверждает брони.
- **Администратор** — модерирует объявления, блокирует пользователей, разбирает споры.

**Внешние системы:**

- **Платёжный шлюз** (например, ЮKassa) — проводит оплату и возвраты.
- **SMS/Email-провайдер** — доставляет уведомления.
- **Сервис карт** (Яндекс.Карты) — геокодирование адресов (опционально, для отображения на карте).

---

## 3. Пользовательские сценарии

1. Как **арендатор**, я хочу искать квартиры по городу, датам и цене, чтобы выбрать подходящий вариант.
2. Как **арендатор**, я хочу забронировать квартиру на выбранные даты и оплатить её, чтобы гарантировать проживание.
3. Как **арендатор**, я хочу получить договор аренды в электронном виде, чтобы иметь подтверждение сделки.
4. Как **арендатор**, я хочу оставить отзыв после проживания, чтобы помочь другим пользователям.
5. Как **арендодатель**, я хочу опубликовать объявление с фото и календарём, чтобы сдавать жильё.
6. Как **арендодатель**, я хочу видеть список броней на мои объекты, чтобы управлять загрузкой.
7. Как **администратор**, я хочу модерировать объявления, чтобы блокировать мошенничество.
8. Как **арендатор**, я хочу отменить бронь и получить возврат, если планы изменились.

---

## 4. Доменные события (в прошедшем времени)

- `ОбъявлениеСоздано` (ListingCreated)
- `ОбъявлениеОпубликовано` (ListingPublished)
- `ОбъявлениеЗаблокированоМодератором` (ListingBlocked)
- `БроньСоздана` (BookingCreated)
- `ДатыУдержаны` (DatesHeld)
- `ОплатаИнициирована` (PaymentInitiated)
- `ОплатаПрошла` (PaymentCompleted)
- `ОплатаОтклонена` (PaymentFailed)
- `БроньПодтверждена` (BookingConfirmed)
- `БроньОтменена` (BookingCancelled)
- `БроньИстекла` (BookingExpired)
- `ДоговорСформирован` (ContractGenerated)
- `ДоговорПодписан` (ContractSigned)
- `ВозвратВыполнен` (RefundCompleted)
- `ОтзывОставлен` (ReviewSubmitted)
- `УведомлениеОтправлено` (NotificationSent)

---

## 5. Ограниченные контексты и глоссарии

### Контекст «Каталог недвижимости» (property-service)

Отвечает за объекты недвижимости, их описание, цены, календарь доступности и поиск.

| Термин | Значение в этом контексте |
| :--- | :--- |
| Объект (Property) | Квартира/апартаменты с адресом, площадью, количеством комнат, ценой за сутки |
| Объявление (Listing) | Публичная карточка объекта с фото и описанием; может быть в статусе DRAFT, PUBLISHED, BLOCKED |
| Календарь доступности | Набор дат, когда объект свободен/занят; управляется арендодателем и бронированием |
| Цена за сутки | Базовая стоимость; может меняться по датам (сезонность) |

> Важно: «Бронь» в этом контексте — это просто занятая дата в календаре. Детали брони (кто, когда, статус) здесь не хранятся.

### Контекст «Бронирование» (booking-service)

Отвечает за процесс бронирования: выбор дат, удержание, статус брони, отмену.

| Термин | Значение в этом контексте |
| :--- | :--- |
| Бронь (Booking) | Резервирование объекта арендатором на диапазон дат со статусом |
| Удержание дат (Hold) | Временная блокировка дат на 15 минут до оплаты |
| Статус брони | PENDING_PAYMENT → CONFIRMED / CANCELLED / EXPIRED |
| Гость | Арендатор в рамках конкретной брони (ФИО, контакты) |

> Важно: «Оплата» здесь — это только ссылка на платёж и его статус; сумма и транзакции хранятся в payment-service.

### Контекст «Оплата» (payment-service)

Отвечает за платежи, возвраты и взаимодействие с внешним шлюзом.

| Термин | Значение в этом контексте |
| :--- | :--- |
| Платёж (Payment) | Транзакция оплаты брони с суммой, валютой, статусом |
| Возврат (Refund) | Обратная транзакция при отмене брони |
| Платёжный шлюз | Внешняя система (ЮKassa), через которую проходит деньги |
| Идемпотентность | Повторный запрос с тем же Idempotency-Key не создаёт второй платёж |

> Важно: «Бронь» здесь — только идентификатор и сумма; статус брони payment-service не хранит.

### Контекст «Договоры» (contract-service)

Отвечает за формирование и хранение договоров аренды (PDF), подписание.

| Термин | Значение в этом контексте |
| :--- | :--- |
| Договор (Contract) | PDF-документ с реквизитами сторон, объектом, датами, суммой |
| Подпись | Отметка о подписании (простая ЭП или акцепт) |
| Шаблон договора | Версионированный шаблон с плейсхолдерами |
| Реквизиты стороны | Паспортные данные/ИНН арендатора и арендодателя |

> Важно: «Бронь» здесь — источник данных для договора; после формирования договор живёт своей жизнью (может быть расторгнут).

### Контекст «Отзывы» (review-service)

Отвечает за отзывы и рейтинги объектов и арендодателей.

| Термин | Значение в этом контексте |
| :--- | :--- |
| Отзыв (Review) | Текст + оценка 1–5, привязанные к завершённой брони |
| Рейтинг | Агрегированная средняя оценка объекта/арендодателя |
| Модерация отзыва | Проверка на запрещённый контент |

> Важно: «Бронь» здесь — только подтверждение, что пользователь действительно жил; детали не хранятся.

### Контекст «Уведомления» (notification-service)

Отвечает за отправку писем/SMS/push по событиям.

| Термин | Значение в этом контексте |
| :--- | :--- |
| Уведомление (Notification) | Запись об отправке с типом, каналом, статусом |
| Шаблон уведомления | Текст с плейсхолдерами под тип события |
| Канал | EMAIL, SMS, PUSH |
| Статус доставки | QUEUED, SENT, FAILED, DELIVERED |

> Важно: «Бронь» здесь — только данные для подстановки в шаблон; бизнес-логики нет.

---

## 6. Карточки сервисов

### property-service

| Поле | Значение |
| :--- | :--- |
| **Название** | `property-service` |
| **Ответственность** | Ведение объектов недвижимости, объявлений, цен и календаря доступности; поиск и фильтрация для арендаторов. |
| **Владеет данными** | Property, Listing, PriceCalendar, AvailabilityCalendar, Photo |
| **Предоставляет** | Sync: `GET /api/v1/listings`, `GET /api/v1/listings/{id}`, `POST /api/v1/listings`, `PATCH /api/v1/listings/{id}`, `GET /internal/v1/listings/{id}/availability`, `POST /internal/v1/listings/{id}/hold`, `POST /internal/v1/listings/{id}/release`. Async: публикует `listing.published`, `listing.blocked`, `listing.price_changed`. |
| **Зависит от** | Подписан на `booking.confirmed`, `booking.cancelled`, `booking.expired` (обновляет календарь). Синхронно никого не вызывает в основном сценарии. |
| **Нефункциональные требования** | Чтение каталога — 1000 RPS, запись — 50 RPS; задержка поиска < 200 мс (p95); критичность высокая (без каталога нет продаж); кэширование в Redis. |
| **Обоснование границы** | (1) Каталог читается в 20 раз чаще, чем пишется — отдельное масштабирование и кэш. (2) Своя модель «Объект/Объявление», отличная от «Брони». (3) Поиск требует поискового движка, не нужного другим сервисам. |

### booking-service

| Поле | Значение |
| :--- | :--- |
| **Название** | `booking-service` |
| **Ответственность** | Управление жизненным циклом брони: создание, удержание дат, подтверждение, отмена, истечение. |
| **Владеет данными** | Booking, BookingGuest, BookingStatusHistory, ProcessedEvent (для идемпотентности) |
| **Предоставляет** | Sync: `POST /api/v1/bookings`, `GET /api/v1/bookings/{id}`, `POST /api/v1/bookings/{id}/cancel`, `GET /internal/v1/bookings/{id}`. Async: публикует `booking.created`, `booking.confirmed`, `booking.cancelled`, `booking.expired`; подписан на `payment.completed`, `payment.failed`, `refund.completed`. |
| **Зависит от** | Sync: `property-service` (проверка доступности и удержание дат), `payment-service` (создание платежа). Async: подписан на события оплаты. |
| **Нефункциональные требования** | 100 RPS на создание, задержка < 500 мс; критичность высокая; строгая согласованность статусов; идемпотентность по Idempotency-Key. |
| **Обоснование границы** | (1) Ядро бизнеса со сложной логикой конкуренции за даты. (2) Отдельная модель «Бронь» с статусной машиной. (3) Высокие требования к консистентности, отличные от каталога. |

### payment-service

| Поле | Значение |
| :--- | :--- |
| **Название** | `payment-service` |
| **Ответственность** | Создание платежей, приём результата от платёжного шлюза, возвраты, аудит транзакций. |
| **Владеет данными** | Payment, Refund, PaymentAuditLog |
| **Предоставляет** | Sync: `POST /api/v1/payments` (внутренний, вызывает booking), `GET /api/v1/payments/{id}`, `POST /internal/v1/payments/{id}/refund`. Async: публикует `payment.completed`, `payment.failed`, `refund.completed`. |
| **Зависит от** | Внешний платёжный шлюз (ЮKassa) по REST/webhook. Async: подписан на `booking.cancelled` (инициирует возврат при необходимости). |
| **Нефункциональные требования** | 50 RPS; задержка < 1 с (с учётом шлюза); критичность высокая; полный аудит всех операций; PCI DSS-совместимость (не хранить карты). |
| **Обоснование границы** | (1) Интеграция с внешней системой и отдельные требования к аудиту/безопасности. (2) Деньги — отдельный контекст с своими инвариантами. (3) Возвраты живут дольше брони. |

### contract-service

| Поле | Значение |
| :--- | :--- |
| **Название** | `contract-service` |
| **Ответственность** | Формирование PDF-договоров аренды по шаблонам, хранение подписанных договоров, выдача ссылок. |
| **Владеет данными** | Contract, ContractTemplate, ContractSignature, ContractFile (метаданные, файл в MinIO) |
| **Предоставляет** | Sync: `GET /api/v1/contracts/{id}`, `GET /api/v1/contracts/{id}/download`, `POST /api/v1/contracts/{id}/sign`, `GET /internal/v1/contracts/by-booking/{bookingId}`. Async: публикует `contract.generated`, `contract.signed`. Подписан на `booking.confirmed`. |
| **Зависит от** | MinIO/S3 (хранение PDF). Async: подписан на `booking.confirmed`, `payment.completed`. |
| **Нефункциональные требования** | 20 RPS; задержка генерации < 2 с; критичность средняя (можно догенерировать позже); хранение файлов 5 лет. |
| **Обоснование границы** | (1) Документооборот — отдельная бизнес-возможность с своим жизненным циклом. (2) Требуется объектное хранилище, не нужное другим. (3) Юридические требования к хранению и версионированию. |

### review-service

| Поле | Значение |
| :--- | :--- |
| **Название** | `review-service` |
| **Ответственность** | Приём отзывов после завершённых броней, расчёт рейтингов, модерация. |
| **Владеет данными** | Review, Rating, ReviewModeration |
| **Предоставляет** | Sync: `POST /api/v1/reviews`, `GET /api/v1/reviews?listingId=`, `GET /api/v1/ratings/{listingId}`. Async: публикует `review.submitted`, `review.moderated`. Подписан на `booking.completed` (бронь завершена — можно оставить отзыв). |
| **Зависит от** | Async: подписан на `booking.completed`. Sync: `booking-service` (проверка, что бронь завершена и принадлежит пользователю) — опционально, можно кэшировать. |
| **Нефункциональные требования** | 30 RPS на запись, 500 RPS на чтение рейтингов; задержка < 300 мс; критичность низкая (сбой не ломает продажи). |
| **Обоснование границы** | (1) Низкая критичность — сбой не должен влиять на бронирование. (2) Своя модель «Отзыв/Рейтинг». (3) Модерация — отдельный процесс. |

### notification-service

| Поле | Значение |
| :--- | :--- |
| **Название** | `notification-service` |
| **Ответственность** | Отправка email/SMS/push по событиям системы, ведение журнала отправок. |
| **Владеет данными** | Notification, NotificationTemplate, DeliveryLog |
| **Предоставляет** | Sync: `GET /api/v1/notifications?userId=` (история для пользователя). Async: подписан на `booking.created`, `booking.confirmed`, `booking.cancelled`, `booking.expired`, `payment.completed`, `payment.failed`, `contract.generated`, `review.moderated`. Публикует `notification.sent`, `notification.failed`. |
| **Зависит от** | Внешние провайдеры (SMTP, SMS-шлюз, FCM). Async: подписан на события других сервисов. |
| **Нефункциональные требования** | 200 событий/с; задержка отправки < 5 с; критичность низкая (сбой не ломает бизнес); ретраи и DLQ. |
| **Обоснование границы** | (1) Интеграция с внешними провайдерами. (2) Низкая критичность — изолируем, чтобы сбой не каскадировал. (3) Своя модель «Уведомление/Шаблон». |

### Отвергнутые варианты разбиения

- **Объединить booking и payment в один сервис.** Отказались: payment интегрируется с внешним шлюзом, требует PCI DSS-аудита и живёт дольше брони (возвраты). Разные нефункциональные требования и частота изменений.
- **Объединить property и booking.** Отказались: каталог читается в 20 раз чаще, чем бронируется; разные профили нагрузки (1000 RPS vs 100 RPS) и разные модели данных («Объект» vs «Бронь»).
- **Выделить user-service.** Отказались: авторизацию и аутентификацию выполняет Keycloak (OAuth 2.0 / OIDC), собственный сервис пользователей — это «сервис на таблицу» без бизнес-логики.
- **Выделить photo-service.** Отказались: слишком мелкое дробление; фото — часть объявления, хранение файлов вынесено в MinIO, а метаданные живут в property-service.

---

## 7. Таблица выбранного ПО

| Компонент | Какие сервисы используют | Обоснование |
| :--- | :--- | :--- |
| **PostgreSQL** (отдельная БД на сервис) | property, booking, payment, contract, review | Транзакции и связи между сущностями: бронь↔гость, платёж↔возврат, договор↔подпись. Строгая схема и ACID критичны для денег и броней. |
| **Redis** | property, booking | Кэш каталога и результатов поиска (property); удержание дат как ключ с TTL 15 минут (booking); распределённые блокировки при конкуренции за даты. |
| **Elasticsearch / OpenSearch** | property | Полнотекстовый поиск и фильтры по многим полям (город, цена, комнаты, даты, удобства). PostgreSQL не справится с 1000 RPS поиска. |
| **Apache Kafka** | booking, payment, contract, review, notification | Большой поток событий, несколько независимых подписчиков (notification, contract, review), повторное чтение и гарантия порядка по ключу bookingId. |
| **MinIO / S3** | contract, property | Хранение PDF-договоров (contract) и фотографий объявлений (property). Объектное хранилище дешевле и надёжнее, чем БД для файлов. |
| **API Gateway (Kong / Spring Cloud Gateway)** | вход для клиента | Единая точка входа, маршрутизация, проверка JWT, rate limiting, CORS. Клиент не ходит напрямую в сервисы. |
| **Keycloak** | Gateway, все сервисы (проверка токена) | OAuth 2.0 / OpenID Connect без собственной реализации; роли арендатор/арендодатель/администратор. |
| **RabbitMQ** (опционально для DLQ) | notification | Очереди задач с ретраями и dead letter queue для неудачных отправок; альтернатива — Kafka с DLQ-топиком. |
| **MongoDB** | notification | Журнал отправок с разной структурой для разных типов писем. |

> Примечание: можно использовать Kafka и для команд, и для событий, но для notification удобнее RabbitMQ с DLQ. В работе выбран Kafka как основной брокер, а DLQ реализуется топиком `*.dlq`.

---

## 8. Архитектурная схема

Файлы: [`docs/architecture.drawio`](docs/architecture.drawio), [`docs/architecture.png`](docs/architecture.png)

---

## 9. Таблица взаимодействий

| № | Инициатор → получатель | Тип | Эндпоинт или событие | Назначение |
| :--- | :--- | :--- | :--- | :--- |
| 1 | client → property | sync | `GET /api/v1/listings?city=&from=&to=&priceMax=` | Поиск объявлений |
| 2 | client → property | sync | `GET /api/v1/listings/{id}` | Карточка объявления |
| 3 | client → booking | sync | `POST /api/v1/bookings` | Создать бронь |
| 4 | client → booking | sync | `POST /api/v1/bookings/{id}/cancel` | Отменить бронь |
| 5 | client → review | sync | `POST /api/v1/reviews` | Оставить отзыв |
| 6 | client → contract | sync | `GET /api/v1/contracts/{id}/download` | Скачать договор |
| 7 | booking → property | sync | `GET /internal/v1/listings/{id}/availability` | Проверить доступность дат |
| 8 | booking → property | sync | `POST /internal/v1/listings/{id}/hold` | Удержать даты на 15 мин |
| 9 | booking → property | sync | `POST /internal/v1/listings/{id}/release` | Снять удержание (компенсация) |
| 10 | booking → payment | sync | `POST /internal/v1/payments` | Создать платёж, получить ссылку |
| 11 | payment → booking | async | `payment.completed` / `payment.failed` | Подтвердить/отклонить бронь |
| 12 | booking → property | async | `booking.confirmed` / `booking.cancelled` / `booking.expired` | Обновить календарь |
| 13 | booking → contract | async | `booking.confirmed` | Инициировать формирование договора |
| 14 | booking → notification | async | `booking.created` / `booking.confirmed` / `booking.cancelled` / `booking.expired` | Уведомить стороны |
| 15 | payment → notification | async | `payment.completed` / `payment.failed` / `refund.completed` | Уведомить об оплате/возврате |
| 16 | contract → notification | async | `contract.generated` / `contract.signed` | Уведомить о договоре |
| 17 | review → notification | async | `review.moderated` | Уведомить об отзыве |
| 18 | payment → booking | async | `refund.completed` | Подтвердить возврат |

**Итого:** синхронных — 10 (≥3 ✅), асинхронных — 8 (≥2 ✅).

---

## 10. Диаграммы последовательности

### 10.1 Успешный сценарий: бронирование + оплата + договор (затрагивает 4 сервиса)

Файл: [`docs/sequence-success.png`](docs/sequence-success.png)

**Шаги:**
1. Client → Gateway: `POST /api/v1/bookings` (Idempotency-Key, listingId, dates, guest).
2. Gateway → booking: проксирует запрос (JWT проверен).
3. booking → property: `GET /internal/v1/listings/{id}/availability?from=&to=`.
4. property → booking: `200 OK` (даты свободны).
5. booking → property: `POST /internal/v1/listings/{id}/hold` (TTL 15 мин).
6. property → booking: `200 OK` (holdId).
7. booking: создаёт Booking в статусе `PENDING_PAYMENT`.
8. booking → payment: `POST /internal/v1/payments` (bookingId, amount, Idempotency-Key).
9. payment → Payment Gateway: создаёт платёж, получает `paymentUrl`.
10. payment → booking: `201 Created` (paymentId, paymentUrl).
11. booking → Kafka: публикует `booking.created`.
12. Kafka → notification: `booking.created` → отправляет письмо.
13. booking → Client (через Gateway): `201 Created` (bookingId, status=PENDING_PAYMENT, paymentUrl, expiresAt).
14. Client → Payment Gateway: пользователь оплачивает по `paymentUrl`.
15. Payment Gateway → payment: webhook `payment.succeeded`.
16. payment: обновляет Payment → `COMPLETED`, публикует `payment.completed`.
17. Kafka → booking: `payment.completed` (проверка eventId).
18. booking: статус → `CONFIRMED`, публикует `booking.confirmed`.
19. Kafka → property: `booking.confirmed` → даты помечаются занятыми.
20. Kafka → contract: `booking.confirmed` → генерирует PDF, публикует `contract.generated`.
21. Kafka → notification: `booking.confirmed` и `contract.generated` → письма.
22. Client → Gateway → contract: `GET /api/v1/contracts/{id}/download` → PDF.

### 10.2 Сценарий сбоя: оплата отклонена (компенсация)

Файл: [`docs/sequence-failure.png`](docs/sequence-failure.png)

**Шаги:**
1. Шаги 1–12 как в успешном сценарии.
2. Client → Payment Gateway: оплата.
3. Payment Gateway → payment: webhook `payment.canceled`.
4. payment: Payment → `FAILED`, публикует `payment.failed`.
5. Kafka → booking: `payment.failed`.
6. booking: статус → `CANCELLED`, публикует `booking.cancelled`.
7. booking → property: `POST /internal/v1/listings/{id}/release` — **компенсирующее действие**.
8. property → booking: `200 OK` (даты свободны).
9. Kafka → property: `booking.cancelled` → календарь обновлён (идемпотентно).
10. Kafka → notification: `payment.failed` + `booking.cancelled` → письмо.

**Другие сбои и поведение:**
- **Пользователь не оплатил за 15 минут:** TTL hold в Redis истекает; фоновая задача booking переводит бронь в `EXPIRED`, публикует `booking.expired` → property освобождает даты, notification уведомляет.
- **property недоступен при создании брони:** booking возвращает `503` с `Retry-After`; клиент повторяет с тем же Idempotency-Key. Circuit breaker в booking размыкает цепь после N ошибок.
- **payment недоступен:** booking сохраняет бронь в `PENDING_PAYMENT` и ставит задачу на повторное создание платежа (outbox + retry); клиент получает `202 Accepted`.
- **Событие доставлено дважды:** booking хранит `ProcessedEvent(eventId)`; payment хранит `Idempotency-Key`; property hold/release идемпотентны по `holdId`.
- **Kafka недоступна:** outbox-паттерн — событие пишется в БД в той же транзакции, отдельный publisher пересылает в Kafka.

---

## 11. Перечень событий

| Топик | Событие | Издатель | Подписчики | Ссылка на схему |
| :--- | :--- | :--- | :--- | :--- |
| `property.events` | `listing.published`, `listing.blocked`, `listing.price_changed` | property-service | notification | `api/property-service.yaml#/components/schemas/ListingEvent` |
| `booking.events` | `booking.created`, `booking.confirmed`, `booking.cancelled`, `booking.expired`, `booking.completed` | booking-service | property, contract, review, notification | `api/booking-service.yaml#/components/schemas/BookingEvent` |
| `payment.events` | `payment.completed`, `payment.failed`, `refund.completed` | payment-service | booking, notification | `api/payment-service.yaml#/components/schemas/PaymentEvent` |
| `contract.events` | `contract.generated`, `contract.signed` | contract-service | notification | `api/contract-service.yaml#/components/schemas/ContractEvent` |
| `review.events` | `review.submitted`, `review.moderated` | review-service | notification | `api/review-service.yaml#/components/schemas/ReviewEvent` |
| `notification.events` | `notification.sent`, `notification.failed` | notification-service | — (аудит) | `api/notification-service.yaml#/components/schemas/NotificationEvent` |

**Общая структура события** (во всех сервисах):

    {
      "eventId": "uuid",
      "eventType": "booking.confirmed",
      "schemaVersion": 1,
      "occurredAt": "2026-10-01T18:04:12Z",
      "correlationId": "uuid",
      "producer": "booking-service",
      "payload": { }
    }

Ключ партиционирования — `bookingId` (для событий брони/оплаты/договора) или `listingId` (для property), чтобы события одной сущности шли по порядку.

---

## 12. Ссылки на OpenAPI-файлы

- [`api/property-service.yaml`](api/property-service.yaml)
- [`api/booking-service.yaml`](api/booking-service.yaml)
- [`api/payment-service.yaml`](api/payment-service.yaml)
- [`api/contract-service.yaml`](api/contract-service.yaml)
- [`api/review-service.yaml`](api/review-service.yaml)
- [`api/notification-service.yaml`](api/notification-service.yaml)


---

## Лабораторная работа №4: Реализация микросервисов

### Реализованные сервисы

| Сервис | Порт | Роль |
| :--- | :--- | :--- |
| `api-gateway` | 8080 | Единая точка входа |
| `property-service` | 8081 | Каталог недвижимости |
| `booking-service` | 8082 | Бронирование |
| `payment-service` | 8083 | Платежи |
| `contract-service` | 8084 | Договоры |
| `notification-service` | 8085 | Уведомления |
| `review-service` | 8086 | Отзывы |

### Как запустить

1.  Поднять инфраструктуру: `docker compose up -d` (PostgreSQL + Kafka).
2.  Создать базы данных (если ещё не созданы): `property_db`, `booking_db`, `payment_db`, `contract_db`, `review_db`.
3.  Запустить все 7 приложений из IDE (или через `mvn spring-boot:run`).
4.  Импортировать коллекцию Postman из `postman/rental-collection.json`.

### Реализованные требования ЛР4

- ✅ 6 микросервисов + API Gateway.
- ✅ Синхронные взаимодействия: `booking → property` (availability, hold, release).
- ✅ Асинхронные взаимодействия через Kafka: `booking → notification`, `payment → booking`, `booking → contract`.
- ✅ Сага с компенсацией: при `payment.failed` бронь отменяется, даты освобождаются.
- ✅ Единая модель ошибок (Problem Details / RFC 7807).
- ✅ Идемпотентность (заголовок `Idempotency-Key` в `booking-service`).
- ✅ Логирование в каждом сервисе.
- ✅ Unit-тесты и интеграционные тесты.

### Демонстрация сценариев

См. [`docs/demo-scenarios.md`](docs/demo-scenarios.md).


---

## Лабораторная работа №5: CI/CD

[![CI/CD Pipeline](https://github.com/berberovaannna/rental-microservices/actions/workflows/ci-cd.yml/badge.svg)](https://github.com/berberovaannna/rental-microservices/actions/workflows/ci-cd.yml)

### Что делает пайплайн
- **build-and-test**: сборка и запуск unit-тестов для каждого из 7 сервисов (матрица).
- **build-and-push**: сборка Docker-образа и публикация в GitHub Container Registry (ghcr.io).
- **deploy-staging** (опционально): развёртывание в тестовое окружение на раннере через Docker Compose.

### Как проверить
1. Зайти на GitHub → **Actions**.
2. Открыть последний запуск **CI/CD Pipeline**.
3. Убедиться, что все jobs зелёные.

Подробное описание — в [`docs/cicd.md`](docs/cicd.md).
