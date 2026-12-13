# Web Chat (JavaTestTask)

Веб-приложение для обмена сообщениями в реальном времени, реализованное на Java и Spring Boot.
*Проект был реализован как тестовое задание в компанию RinQ на позицию Java Backend Developer*

## Стек технологий

* **Backend:** Java [17 / 21], Spring Boot, Spring Web / Spring WebSocket, Spring Security
* **База данных:** PostgreSQL, Spring Data JPA / Hibernate
* **Frontend:** Thymeleaf, HTML, CSS, JavaScript
* **Сборка:** Maven

## Основной функционал

* Регистрация / вход пользователя в чат (указание имени пользователя)
* Отправка и получение сообщений в реальном времени (через WebSocket / STOMP или REST)
* Отображение списка участников и системных уведомлений (вход/выход из чата)

## Структура проекта

```text
src/main/java/com/github/memento_mori/web_chat/
├── config/          # Конфигурация WebSocket, Security и бинов
├── controller/      # Контроллеры приложения
│   ├── ChatController.java  # Обработка сообщений чата (WebSocket / REST)
│   └── WebController.java   # Маршрутизация HTML-страниц
├── model/           # Модели данных и DTO сообщений
├── repository/      # Репозитории для работы с БД (если есть)
└── service/         # Бизнес-логика чата
```

## Запуск проекта

### Требования
* JDK [17 или выше]
* Maven [3.8+]
* [PostgreSQL / Docker — если используется внешняя БД]

### Инструкция по запуску

1. **Клонируйте репозиторий:**
   ```bash
   git clone https://github.com
   cd JavaTestTask
   ```

2. **Настройте конфигурацию (при необходимости):**
   Проверьте настройки порта и подключения к БД в файле `src/main/resources/application.properties` (или `application.yml`).

3. **Соберите и запустите приложение:**
   ```bash
   ./mvnw spring-boot:run
   ```
   *(Для Windows используйте `mvnw.cmd spring-boot:run`)*

4. **Откройте в браузере:**
   Перейдите по адресу `http://localhost:8080`
