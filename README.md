# Travel Planner — курсова робота

Вебзастосунок для планування подорожей на Spring Boot. Користувач створює план подорожі, додає до нього локації в потрібному порядку, бачить маршрут на карті, довжину маршруту, витрати й залишок бюджету. Публічними планами можна ділитися та копіювати їх собі.

## Технології

- Java 17, Maven
- Spring Boot 3.3.4: Spring MVC, Thymeleaf, Spring Data JPA, Spring Security, Validation, Actuator
- PostgreSQL 16 + Flyway (міграції `src/main/resources/db/migration`)
- H2 (лише для автоматичних тестів), JUnit 5, Mockito, MockMvc
- Leaflet + OpenStreetMap для карти маршруту

## Запуск

1. Запустити PostgreSQL (потрібен Docker Desktop):
   ```
   docker compose up -d
   ```
2. Запустити застосунок:
   ```
   mvn spring-boot:run
   ```
   або клас `TravelPlannerApplication` в IntelliJ IDEA.
3. Відкрити http://localhost:8080

Під час першого запуску Flyway створить таблиці та додасть демонстраційні дані.

Параметри БД можна змінити змінними середовища `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`.

## Облікові записи

| Логін | Пароль | Роль |
|---|---|---|
| admin | admin123 | ADMIN — повний контроль над усіма планами та користувачами |
| traveler | user123 | USER — керує лише власними планами |
| olena | user123 | USER |

Нові користувачі реєструються через сторінку «Реєстрація» і отримують роль USER.

## Ролі та можливості

- **Гість**: перегляд і пошук публічних планів, реєстрація.
- **USER**: створення, редагування й видалення власних планів і локацій, зміна порядку маршруту, копіювання публічних планів.
- **ADMIN**: усе, що USER, але для будь-яких планів, а також блокування користувачів, зміна ролей, сторінка «Стан системи» та ендпоінти Actuator.

## Тести

```
mvn test
```

## Структура

```
src/main/java/sumdu/edu/ua/travel
├── domain        JPA-сутності: AppUser, TravelPlan, Location, Role
├── repository    Spring Data JPA репозиторії та специфікації пошуку
├── service       бізнес-логіка, правила доступу, розрахунок маршруту
├── security      користувачі Spring Security, журнал подій входу
├── web           контролери, форми, обробка помилок
├── actuator      власний health-індикатор, info і сторінка стану
└── config        конфігурація безпеки
```
