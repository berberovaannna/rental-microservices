# Сценарии демонстрации (ЛР4)

## 1. Успешный сценарий (Happy Path)

1. **Создание объявления:** `POST http://localhost:8080/api/v1/listings` (через API Gateway).
2. **Создание брони:** `POST http://localhost:8080/api/v1/bookings` с заголовком `Idempotency-Key`.
    - `booking-service` синхронно вызывает `property-service` (проверка доступности и удержание дат).
    - `booking-service` публикует событие `booking.created` в Kafka.
    - `notification-service` логирует «отправку письма».
3. **Создание платежа:** `POST http://localhost:8083/internal/v1/payments` (напрямую в payment-service).
4. **Имитация успешной оплаты:** `POST http://localhost:8083/internal/v1/payments/webhook` с `status: "succeeded"`.
    - `payment-service` публикует `payment.completed`.
    - `booking-service` обновляет статус брони на `CONFIRMED` и публикует `booking.confirmed`.
    - `contract-service` генерирует договор.
    - `notification-service` логирует «отправку письма о подтверждении».
5. **Проверка:** `GET http://localhost:8080/api/v1/bookings/{id}` — статус `CONFIRMED`.
6. **Получение договора:** `GET http://localhost:8084/api/v1/contracts/by-booking/{bookingId}`.

**Результат:** Все сервисы отработали, бронь подтверждена, договор сгенерирован.

## 2. Сценарий сбоя (Сага)

1. **Создание брони:** аналогично п. 2 успешного сценария (новая бронь, новые даты).
2. **Создание платежа:** аналогично п. 3.
3. **Имитация отклонения оплаты:** `POST http://localhost:8083/internal/v1/payments/webhook` с `status: "canceled"`.
    - `payment-service` публикует `payment.failed`.
    - `booking-service` получает событие, меняет статус брони на `CANCELLED`.
    - `booking-service` вызывает компенсацию: `POST /internal/v1/listings/{listingId}/release` в `property-service`.
    - `property-service` освобождает удержанные даты.
4. **Проверка:** `GET http://localhost:8080/api/v1/bookings/{id}` — статус `CANCELLED`.
5. **Проверка компенсации:** в логах `property-service` должно быть `Released hold h-...` (без предупреждений).

**Результат:** Бронь отменена, удержание дат снято (сага с компенсацией выполнена).

## Взаимодействия (что реально, что мок)

- **Реальные сервисы:** property, booking, payment, contract, notification, review.
- **Моки:** внешний платёжный шлюз имитируется через эндпоинт `/webhook` в `payment-service`. Реальная интеграция с ЮKassa не требуется.