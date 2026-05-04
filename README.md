# Ktor Clean Architecture

Веб-приложение на Kotlin, построенное с использованием фреймворка **Ktor** и архитектурного паттерна **Clean Architecture** (Чистая архитектура).

## Технологический стек

| Категория | Технологии |
|-----------|------------|
| **Язык** | Kotlin 2.3.0 (JVM 21) |
| **Фреймворк** | Ktor 3.4.2 (Netty) |
| **БД** | PostgreSQL + Exposed ORM + Flyway миграции |
| **Кэш** | Redis (Jedis) |
| **DI** | Koin 4.2.1 |
| **Auth** | JWT + BCrypt |
| **Мониторинг** | Micrometer + Prometheus + OpenTelemetry |
| **API Документация** | OpenAPI (smiley4) + Swagger UI |
| **Валидация** | Jakarta Validation + Hibernate Validator |
| **Мессенджер** | Kafka |

## Архитектура проекта

Проект следует принципам Clean Architecture с разделением на слои:

```
src/main/kotlin/
├── core/              # Ядро приложения (инфраструктура)
│   ├── config/        # Конфигурации (App, DB, JWT, Swagger, etc.)
│   ├── db/            # База данных и миграции
│   ├── di/            # Dependency Injection (Koin модули)
│   ├── failures/      # Обработка ошибок
│   ├── localization/  # i18n локализация
│   └── shared/        # Общие утилиты
├── domain/            # Доменная логика
│   ├── dto/           # Data Transfer Objects
│   ├── filter/        # Фильтры
│   ├── mapper/        # Мапперы
│   ├── openapi/       # OpenAPI схемы
│   ├── source/        # Источники данных (абстракции)
│   └── use_case/      # Use Cases (команды и запросы)
├── infrastructure/    # Реализация инфраструктуры
│   ├── filter/        # Конкретные фильтры
│   └── source/        # Реальные источники (DB, Cache)
└── presentation/      # Слой представления
    └── controller/    # Контроллеры/роуты
```

## Функциональность

- **RBAC** — система управления доступом на основе ролей
  - Роли (Role)
  - Разрешения (Permission)
  - Связь ролей и разрешений (RolePermission)

## Возможности Ktor

- CORS, Compression, Caching headers
- Rate limiting
- WebSockets
- Request validation
- Call logging и metrics
- Сессии

## Запуск

```bash
./gradlew run
```

## Сборка

```bash
./gradlew build
```
Поработаем с RolePermission (для изучения нюансов в Command.md)
Проверим DTO kotlin/domain/dto
Затем Автомаппер kotlin/domain/mapper
Затем Фильтры kotlin/infrastructure/filter
1.Сначала создадим DbSource и DbSourceImpl
kotlin/domain/source/db (interface)
kotlin/infrastructure/source/db  (class impl)
2.Зарегистируруем в DiModule
kotlin/core/di/koin/DbSourceDiModule.kt
3.Создадим UseCase kotlin/domain/use_case
3.1 Command - Create (проверка чтобы не было схожих roleId permissionId),Delete,BulkCreate (проверка чтобы не было схожих roleId permissionId) BulkDelete
3.2 Query - GetAll, Paginate, GetById
3.3 Добавим в Di Module kotlin/core/di/koin/usecase
4.Создадим Контроллер
kotlin/presentation/controller
И зарегаем в kotlin/Routing.kt