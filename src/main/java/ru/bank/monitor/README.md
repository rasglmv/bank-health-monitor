# Bank Health Monitor

Сервис мониторинга доступности банковских микросервисов.

## Описание

Приложение периодически опрашивает health-эндпоинты зарегистрированных сервисов (в формате Spring Boot Actuator), сохраняет историю проверок в PostgreSQL и предоставляет REST API для управления сервисами и получения статистики доступности (периоды недоступности, процент доступности).

## Технологии

- Java 17/21 (запуск на JDK 25)
- Spring Boot 4.2.1
- Spring Web, Spring Data JPA, Spring Security (JWT)
- PostgreSQL 16
- Flyway (миграции БД)
- Springdoc OpenAPI (Swagger UI)
- WireMock (моки сервисов для демонстрации)
- Docker / Docker Compose

## Требования

- JDK 17+ (проверено на JDK 25)
- Maven 3.9+ (или Maven Wrapper `mvnw`)
- Docker Desktop (для PostgreSQL и WireMock)

## Запуск

### 1. Поднять инфраструктуру (PostgreSQL + WireMock)

```bash
docker compose up -d