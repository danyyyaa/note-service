# Note Service

**Note Service** — backend-проект для управления заметками, построенный на Java 21 и Spring Boot с использованием микросервисной архитектуры и асинхронного взаимодействия между компонентами.

Проект демонстрирует практическое применение современных backend-технологий: REST API, JWT-аутентификацию, Apache Kafka, PostgreSQL, MongoDB, ClickHouse, кэширование и распределённую трассировку.

## Основные возможности

- CRUD-операции с заметками.
- JWT-аутентификация и авторизация пользователей.
- Разграничение доступа к заметкам по владельцам.
- История изменений заметок (Revision Management).
- Экспорт заметок в различные форматы.
- Ограничение количества заметок с конфигурированием через Spring Profiles.
- Кэширование результатов запросов.
- Асинхронная обработка событий через Apache Kafka.
- Обработка повторных доставок и Dead Letter Topic (DLT).
- Сохранение журнала событий в MongoDB.
- Сбор аналитических данных в ClickHouse.

## Архитектура и технологии

| Компонент | Технологии |
|---|---|
| Язык | Java 21 |
| Backend | Spring Boot, Spring Web |
| API Gateway | Spring Cloud Gateway |
| Security | Spring Security, JWT |
| Основная БД | PostgreSQL |
| ORM | Spring Data JPA, Hibernate |
| Миграции БД | Liquibase |
| Кэширование | Spring Cache (In-Memory) |
| Брокер сообщений | Apache Kafka |
| Документная БД | MongoDB |
| Аналитическая БД | ClickHouse |
| Мониторинг | Actuator, Micrometer, Prometheus, Grafana |
| Distributed Tracing | Zipkin, W3C Trace Context |
| Тестирование | JUnit 5, Mockito, Testcontainers |
| Инфраструктура | Docker, Docker Compose |

## Архитектурные решения

- **Event-Driven Architecture** — асинхронное взаимодействие компонентов через Kafka.
- **Database per Purpose** — использование PostgreSQL, MongoDB и ClickHouse для разных сценариев работы с данными.
- **Dead Letter Topic** — обработка сообщений, которые не удалось обработать после повторных попыток.
- **Optimistic Locking** — предотвращение конфликтов конкурентного обновления данных с помощью `@Version`.
- **Caching** — снижение количества обращений к базе данных.
- **Centralized Exception Handling** — централизованная обработка исключений.
- **Distributed Tracing** — отслеживание запросов между сервисами с помощью Zipkin.
- **Observability** — сбор метрик и мониторинг состояния приложения через Prometheus и Grafana.

## Запуск проекта

Для запуска инфраструктуры используется Docker Compose.

```bash
docker compose up -d
```

Настройки подключения к базам данных, Kafka и другим компонентам задаются через конфигурацию приложения.



<img width="442" height="812" alt="image" src="https://github.com/user-attachments/assets/b021f1c5-445d-4c81-a554-c2e8acdc8723" />
