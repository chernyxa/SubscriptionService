# Subscription Service

Проект для тестового задания: сервис управления подписками и cache-сервис в одном Spring Boot приложении.

## Стек

- Java 17
- Spring Boot
- PostgreSQL
- RabbitMQ
- Redis
- Maven
- JUnit 5 + Mockito

## Структура

- `subscription` — активация/деактивация подписок и выставление счетов.
- `outbox` — сохранение событий в БД и последующая отправка в RabbitMQ.
- `cache` — обработка событий и хранение информации о пользователе в Redis.
- `config` — общая конфигурация приложения и RabbitMQ.

## Запуск

```bash
docker compose up -d
mvn test
mvn spring-boot:run
```

RabbitMQ UI доступен по адресу `http://localhost:15672`.
Логин и пароль: `guest` / `guest`.

## API

В запросах ниже `activationDate` должна быть текущей датой или датой в будущем.

### Активация подписки

```bash
curl -X POST http://localhost:8080/api/subscriptions/activate \
  -H 'Content-Type: application/json' \
  -d '{
    "userId": "0b8b1784-b5ef-4b19-916e-b9d6f4d85847",
    "type": "BASIC",
    "activationDate": "YYYY-MM-DD"
  }'
```

### Деактивация подписки

```bash
curl -X POST http://localhost:8080/api/subscriptions/deactivate \
  -H 'Content-Type: application/json' \
  -d '{
    "userId": "0b8b1784-b5ef-4b19-916e-b9d6f4d85847",
    "type": "BASIC"
  }'
```

### Ручной запуск биллинга

```bash
curl -X POST 'http://localhost:8080/api/billing/run?date=YYYY-MM-DD'
```

### Получение информации о пользователе

```bash
curl 'http://localhost:8080/api/users/0b8b1784-b5ef-4b19-916e-b9d6f4d85847?page=0&size=10'
```

