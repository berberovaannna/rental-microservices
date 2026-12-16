# CI/CD Pipeline (Лабораторная работа №5)

## Выбор платформы

Выбрана **GitHub Actions**, потому что:
- Репозиторий уже размещён на GitHub.
- Встроенный `GITHUB_TOKEN` для аутентификации в GitHub Container Registry (ghcr.io).
- Поддержка матричных сборок (`strategy.matrix`) — один workflow для 7 сервисов.
- Бесплатно для публичных репозиториев.

## Этапы пайплайна

Workflow `.github/workflows/ci-cd.yml` запускается при `push` в `main` и при создании Pull Request.

### Job 1: `build-and-test` (матрица по 7 сервисам)
- Checkout кода.
- Установка JDK 21 (Temurin) с кэшированием Maven.
- Кэширование Maven Wrapper (`~/.m2/wrapper`).
- Запуск unit-тестов: `./mvnw test -Dtest='!*IntegrationTest,!*ApplicationTests' -Dsurefire.failIfNoSpecifiedTests=false`.
- Интеграционные тесты исключены, потому что в CI-раннере нет PostgreSQL и Kafka.

### Job 2: `build-and-push` (матрица по 7 сервисам, только push в main)
- Логин в GitHub Container Registry (`ghcr.io`) через `GITHUB_TOKEN`.
- Сборка Docker-образа из `Dockerfile` каждого сервиса.
- Публикация образа с тегами `latest` и `${{ github.sha }}`.

### Job 3: `deploy-staging` (опционально, только push в main)
- Поднимает `docker-compose.ci.yml` (PostgreSQL, Kafka, property-service, booking-service).
- Создаёт базы данных `property_db` и `booking_db`.
- Ждёт 90 секунд.
- Проверяет health-эндпоинты `http://localhost:8081/actuator/health` и `http://localhost:8082/actuator/health`.
- Останавливает контейнеры.

## Как проверить работу

1. Зайти на GitHub → вкладка **Actions**.
2. Открыть последний запуск **CI/CD Pipeline**.
3. Убедиться, что все jobs зелёные.

## Обработка сбоев

В процессе настройки пайплайн сталкивался с ошибками, которые были успешно исправлены:
- Дублирование зависимости `spring-boot-starter-webmvc-test` в `pom.xml` → удалено.
- Отсутствие прав на исполнение `mvnw` в Dockerfile → добавлено `RUN chmod +x mvnw`.
- Rate limiting Docker Hub (HTTP 429) → добавлено `max-parallel: 2` в матрицу.
- Rate limiting Maven Central (HTTP 429) → кэширование Maven через `actions/setup-java@v4` с `cache: maven` и `actions/cache@v4` для `~/.m2/wrapper`.
- Отсутствие проброса портов в `docker-compose.ci.yml` → добавлены `ports` для `property-service` и `booking-service`.
- Отсутствие баз данных в CI → добавлен шаг `Create databases`.

## Скриншоты

### Успешный запуск #22
![Успешный запуск](screenshots/01-success-run.png)

### Unit-тесты (booking-service)
![Unit-тесты](screenshots/02-unit-tests.png)

### Публикация Docker-образа (property-service)
![Публикация образа](screenshots/03-build-push.png)

### Deploy-staging (healthcheck)
![Deploy-staging](screenshots/04-deploy-staging.png)