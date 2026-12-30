<h1 align="center">🎬 Filmorate</h1>

<p align="center">
  <strong>REST API для управления каталогом фильмов и пользователями</strong>
</p>

<p align="center">
  Учебный backend-проект на Java и Spring Boot в рамках курса Яндекс Практикума.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21" />
  <img src="https://img.shields.io/badge/Spring_Boot-3.5.12-43852D?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot 3.5.12" />
  <img src="https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white" alt="Apache Maven" />
  <img src="https://img.shields.io/badge/JUnit-5-25845C?style=for-the-badge&logo=junit5&logoColor=white" alt="JUnit 5" />
  <img src="https://img.shields.io/badge/Postman-E05320?style=for-the-badge&logo=postman&logoColor=white" alt="Postman" />
  <img src="https://img.shields.io/badge/GitHub_Actions-CI-1967B3?style=for-the-badge&logo=githubactions&logoColor=white" alt="GitHub Actions CI" />
</p>

<p align="center">
  <a href="#about">О проекте</a> ·
  <a href="#api">REST API</a> ·
  <a href="#architecture">Архитектура</a> ·
  <a href="#getting-started">Запуск</a> ·
  <a href="#testing">Тестирование</a>
</p>

---

## Содержание

- [О проекте](#about)
- [Постановка задачи](#requirements)
- [Функциональность](#features)
- [REST API и примеры использования](#api)
- [Технологический стек](#tech-stack)
- [Архитектура](#architecture)
- [Структура проекта](#project-structure)
- [Описание компонентов](#components)
- [Диаграмма классов](#class-diagram)
- [Запуск приложения](#getting-started)
- [Тестирование](#testing)
- [Полученные навыки](#skills)
- [Ограничения текущей реализации](#limitations)

<a name="about"></a>
## О проекте

**Filmorate** — серверное приложение для работы с фильмами и пользователями. Оно предоставляет HTTP-интерфейс для создания, обновления и получения списков сущностей, проверяет входные данные и обеспечивает единообразную обработку предусмотренных ошибок API.

Проект реализован в рамках этапа «Filmorate: каркас Spring Boot приложения» курса Яндекс Практикума. Его цель — освоить разработку backend-приложений с использованием Spring Boot, Spring MVC, Dependency Injection и автоматизированного тестирования.

В основе реализации лежит слоистая архитектура (Layered Architecture). HTTP-интерфейс, бизнес-логика и хранение данных разделены, что позволяет развивать их независимо в пределах согласованных контрактов.

<a name="requirements"></a>
## Постановка задачи

На текущем этапе необходимо:

- Описать доменные модели `Film` и `User`.
- Реализовать REST-контроллеры для создания, обновления и получения списков фильмов и пользователей.
- Валидировать входные данные в соответствии с бизнес-правилами.
- Использовать оперативную память для хранения сущностей и назначать им уникальные в пределах каждого хранилища идентификаторы.
- Логировать значимые операции и ошибки обработки запросов.
- Проверять поведение приложения автоматизированными тестами.

<a name="features"></a>
## Функциональность

| Возможность | Поведение приложения |
|---|---|
| Управление фильмами | Создание, обновление и получение списка фильмов |
| Управление пользователями | Создание, обновление и получение списка пользователей |
| Валидация | Проверка полей моделей средствами Jakarta Bean Validation и бизнес-правил в сервисах |
| Нормализация имени | Использование логина как отображаемого имени, если имя отсутствует или состоит из пробельных символов |
| Управление идентификаторами | Автоматическое назначение последовательных целочисленных ID, начиная с 1 отдельно для фильмов и пользователей |
| Хранение данных | In-memory хранилища с сохранением порядка добавления сущностей |
| Обработка ошибок | JSON-ответы с описанием ошибок валидации и отсутствующих сущностей |
| Логирование | События создания и обновления на уровне INFO, обработанные ошибки запросов на уровне WARN |

### Правила валидации фильмов

| Поле | Тип Java | Ограничение |
|---|---|---|
| `id` | `int` | При создании назначается автоматически; при обновлении должен быть положительным |
| `name` | `String` | Обязательное непустое название, не состоящее только из пробельных символов |
| `description` | `String` | Не более 200 символов; допускается отсутствие значения |
| `releaseDate` | `LocalDate` | Если указана — не ранее 28 декабря 1895 года |
| `duration` | `int` | Положительная продолжительность в минутах |

### Правила валидации пользователей

| Поле | Тип Java | Ограничение |
|---|---|---|
| `id` | `int` | При создании назначается автоматически; при обновлении должен быть положительным |
| `email` | `String` | Обязательный адрес электронной почты, проверяемый аннотациями `@NotBlank` и `@Email` |
| `login` | `String` | Обязательный непустой логин без пробельных символов, соответствующий шаблону `\S+` |
| `name` | `String` | Необязательное отображаемое имя; при отсутствии или пустом значении заменяется логином |
| `birthday` | `LocalDate` | Если указана — не позднее текущей даты |

При обновлении сущность с существующим ID полностью заменяется переданным объектом после валидации и нормализации. Обновление не создаёт новую запись.

<a name="api"></a>
## REST API и примеры использования

Базовый адрес при локальном запуске: `http://localhost:8080`.

API принимает и возвращает JSON. Даты передаются строками формата `YYYY-MM-DD`.

### Endpoints

| Метод | Путь | Назначение | Успешный ответ |
|---|---|---|---|
| `POST` | `/films` | Создать фильм | `201 Created` |
| `PUT` | `/films` | Обновить существующий фильм | `200 OK` |
| `GET` | `/films` | Получить все фильмы | `200 OK` |
| `POST` | `/users` | Создать пользователя | `201 Created` |
| `PUT` | `/users` | Обновить существующего пользователя | `200 OK` |
| `GET` | `/users` | Получить всех пользователей | `200 OK` |

Для `POST` передавать ID не требуется: сервер назначает его самостоятельно, заменяя и переданное клиентом значение. Для `PUT` ID указывается в теле запроса. При получении списка из пустого хранилища возвращается `[]`.

### Создание фильма

```bash
curl -i -X POST http://localhost:8080/films \
  -H 'Content-Type: application/json' \
  -d '{
    "name": "Interstellar",
    "description": "Научно-фантастический фильм о космическом путешествии.",
    "releaseDate": "2014-11-07",
    "duration": 169
  }'
```

Ожидаемый ответ для первого фильма в пустом хранилище — **201 Created**:

```json
{
  "id": 1,
  "name": "Interstellar",
  "description": "Научно-фантастический фильм о космическом путешествии.",
  "releaseDate": "2014-11-07",
  "duration": 169
}
```

<details>
<summary><strong>Дополнительные примеры запросов</strong></summary>

### Создание пользователя без отображаемого имени

```bash
curl -i -X POST http://localhost:8080/users \
  -H 'Content-Type: application/json' \
  -d '{
    "email": "alex@example.com",
    "login": "alex",
    "birthday": "2000-05-15"
  }'
```

Ожидаемый ответ для первого пользователя — **201 Created**. Сервис подставляет логин в поле `name`:

```json
{
  "id": 1,
  "email": "alex@example.com",
  "login": "alex",
  "name": "alex",
  "birthday": "2000-05-15"
}
```

### Обновление фильма

```bash
curl -i -X PUT http://localhost:8080/films \
  -H 'Content-Type: application/json' \
  -d '{
    "id": 1,
    "name": "Interstellar",
    "description": "Обновлённое описание фильма.",
    "releaseDate": "2014-11-07",
    "duration": 169
  }'
```

Если предыдущий фильм существует, сервер возвращает **200 OK** и объект с обновлённым описанием и прежним ID.

### Получение списков

```bash
curl http://localhost:8080/films
curl http://localhost:8080/users
```

Ответом на каждый запрос является JSON-массив сущностей в порядке добавления.

</details>

### Обработка ошибок

| HTTP-статус | Причина |
|---|---|
| `400 Bad Request` | Нарушение ограничений Bean Validation, бизнес-правил, неположительный ID при обновлении, отсутствующее или нечитаемое тело запроса |
| `404 Not Found` | Обновление сущности с положительным ID, отсутствующим в хранилище |

Например, при попытке изменить отсутствующий фильм с ID 999, если остальные поля валидны, ожидается ответ **404 Not Found**:

```json
{
  "error": "Фильм с id 999 не найден"
}
```

Обработчик ошибок валидации моделей объединяет сообщения по полям в одну строку. Формат `{"error": "..."}` используется для исключений, явно обрабатываемых приложением.

<a name="tech-stack"></a>
## Технологический стек

| Технология | Категория | Применение в проекте |
|---|---|---|
| Java 21 | Язык и JDK | Доменные модели, бизнес-логика и серверная часть |
| Spring Boot 3.5.12 | Фреймворк | Запуск приложения, автоконфигурация и управление зависимостями |
| Spring MVC | Web-фреймворк | Маршрутизация HTTP-запросов, REST-контроллеры и обработка исключений |
| Apache Tomcat | Servlet-контейнер | Встроенный HTTP-сервер через Spring Boot Starter Web |
| Jackson | Библиотека | Преобразование JSON и Java-объектов |
| Jakarta Bean Validation | API валидации | Декларативные ограничения полей моделей |
| Hibernate Validator | Реализация Bean Validation | Выполнение проверок аннотаций через Spring Boot Starter Validation |
| Lombok | Библиотека генерации кода | Геттеры, сеттеры, конструкторы для DI и поля логгеров |
| Java Collections, Optional, Time API | Стандартная библиотека | Хранение сущностей, представление отсутствующего результата и работа с датами |
| SLF4J / Logback | API и реализация логирования | Логирование операций и ошибок |
| Apache Maven | Инструмент сборки | Управление зависимостями, сборка и запуск тестов |
| JUnit 5, Spring Boot Test, MockMvc | Тестирование | Модульные, параметризованные и интеграционные тесты HTTP API |
| Postman | API-тестирование | Проверка HTTP-контракта запущенного приложения |
| Git, GitHub Actions | Контроль версий и CI | Ветки разработки и автоматизированные проверки Pull Request |

Версии зависимостей Spring-стека управляются родительским POM Spring Boot. Конфигурация сборки находится в [pom.xml](pom.xml).

<a name="architecture"></a>
## Архитектура

Приложение использует **Layered Architecture** с организацией пакетов по слоям (Package by Layer).

| Слой | Ответственность |
|---|---|
| Controller | Приём HTTP-запросов, преобразование JSON, запуск Bean Validation и делегирование операций сервисам |
| Service | Бизнес-валидация, нормализация данных, управление прикладными операциями и логирование |
| Storage | Контракты хранения и непосредственные операции с данными в оперативной памяти |
| Model | Представление предметной области и декларативные ограничения полей |
| Exception | Исключения приложения; их преобразование в HTTP-ответы выполняет `ErrorHandler` в слое Controller |

### Общая схема взаимодействия

```mermaid
flowchart TD
    Client["HTTP Client"]
    MVC["Spring MVC · Jackson · Validation"]
    FC["FilmController"]
    UC["UserController"]
    FS["FilmService"]
    US["UserService"]
    FT["FilmStorage"]
    UT["UserStorage"]
    FM["InMemoryFilmStorage"]
    UM["InMemoryUserStorage"]
    EH["ErrorHandler"]

    Client -->|HTTP + JSON| MVC
    MVC --> FC
    MVC --> UC
    FC --> FS
    UC --> US
    FS --> FT
    US --> UT
    FT -->|реализация bean| FM
    UT -->|реализация bean| UM
    MVC -.->|обработка исключений| EH

    classDef framework fill:#334155,stroke:#94a3b8,color:#f8fafc,stroke-width:1.5px
    classDef controller fill:#713f12,stroke:#fbbf24,color:#fff7ed,stroke-width:1.5px
    classDef service fill:#14532d,stroke:#86efac,color:#f0fdf4,stroke-width:1.5px
    classDef storage fill:#4338ca,stroke:#c4b5fd,color:#ffffff,stroke-width:1.5px
    classDef memory fill:#164e63,stroke:#67e8f9,color:#ecfeff,stroke-width:1.5px
    classDef error fill:#881337,stroke:#fda4af,color:#fff1f2,stroke-width:1.5px
    class Client,MVC framework
    class FC,UC controller
    class FS,US service
    class FT,UT storage
    class FM,UM memory
    class EH error
```

При создании или обновлении сущности Spring MVC преобразует JSON в модель и запускает валидацию через `@Valid`. Контроллер передаёт объект сервису, который выполняет бизнес-проверки и обращается к хранилищу через интерфейс. Успешный результат возвращается контроллеру и сериализуется обратно в JSON.

При возникновении предусмотренного исключения Spring MVC передаёт его глобальному обработчику `ErrorHandler`, который формирует HTTP-статус и тело ответа.

### Архитектурные принципы

| Принцип / паттерн | Применение |
|---|---|
| Separation of Concerns | Разделение HTTP-логики, бизнес-правил и работы с данными |
| Thin Controller | Контроллеры передают операции сервисам и не управляют коллекциями напрямую |
| Dependency Injection | Spring внедряет зависимости через конструкторы; Lombok генерирует их с помощью `@RequiredArgsConstructor` |
| Dependency Inversion | Сервисы зависят от интерфейсов `FilmStorage` и `UserStorage`, а не от классов In-memory реализации |
| Repository | Хранилища инкапсулируют работу с данными и обозначаются аннотацией `@Repository` |
| Declarative Validation | Ограничения полей моделей описаны аннотациями Bean Validation; контекстные бизнес-правила остаются в сервисах |
| Centralized Exception Handling | `@RestControllerAdvice` централизует обработку предусмотренных ошибок API |

В текущей реализации хранилища используют `LinkedHashMap<Integer, Film>` и `LinkedHashMap<Integer, User>`. `Map.replace()` позволяет обновлять только существующие записи, а `Optional` представляет отсутствие результата обновления. Метод `List.copyOf()` возвращает структурно неизменяемый снимок списка, не выполняя глубокого копирования объектов.

При переходе на постоянное хранилище можно добавить другую реализацию существующих интерфейсов и настроить выбор Spring bean. При сохранении контрактов контроллеры и сервисы не потребуется переписывать исключительно из-за замены способа хранения.

<a name="project-structure"></a>
## Структура проекта

```text
java-filmorate/
├── .github/
│   └── workflows/
│       └── api-tests.yml                   # CI для Pull Request
├── src/
│   ├── main/
│   │   ├── java/ru/yandex/practicum/filmorate/
│   │   │   ├── FilmorateApplication.java   # Точка входа
│   │   │   ├── controller/                 # HTTP API и ошибки
│   │   │   │   ├── FilmController.java
│   │   │   │   ├── UserController.java
│   │   │   │   └── ErrorHandler.java
│   │   │   ├── model/                      # Доменные модели
│   │   │   │   ├── Film.java
│   │   │   │   └── User.java
│   │   │   ├── service/                    # Бизнес-логика
│   │   │   │   ├── FilmService.java
│   │   │   │   └── UserService.java
│   │   │   ├── storage/                    # Контракты хранения
│   │   │   │   ├── FilmStorage.java
│   │   │   │   ├── UserStorage.java
│   │   │   │   └── inmemory/               # Реализации в памяти
│   │   │   │       ├── InMemoryFilmStorage.java
│   │   │   │       └── InMemoryUserStorage.java
│   │   │   └── exception/                  # Исключения приложения
│   │   │       ├── NotFoundException.java
│   │   │       └── ValidationException.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/java/ru/yandex/practicum/filmorate/
├── .gitignore
├── checkstyle.xml
├── suppressions.xml
├── lombok.config
├── pom.xml
└── README.md
```

<a name="components"></a>
## Описание компонентов

### Application

| Компонент | Тип | Назначение |
|---|---|---|
| [`FilmorateApplication`](src/main/java/ru/yandex/practicum/filmorate/FilmorateApplication.java) | Class | Точка входа; запускает Spring Boot-приложение и инициализирует контекст Spring. |

### Model

| Компонент | Тип | Назначение |
|---|---|---|
| [`Film`](src/main/java/ru/yandex/practicum/filmorate/model/Film.java) | Class | Представляет фильм и содержит декларативные ограничения названия, описания и продолжительности. |
| [`User`](src/main/java/ru/yandex/practicum/filmorate/model/User.java) | Class | Представляет пользователя, контактные данные и ограничения электронной почты, логина и даты рождения. |

### Controller

| Компонент | Тип | Назначение |
|---|---|---|
| [`FilmController`](src/main/java/ru/yandex/practicum/filmorate/controller/FilmController.java) | Class | Предоставляет HTTP-операции для ресурса `/films`, валидирует тело запроса через `@Valid` и делегирует работу сервису. |
| [`UserController`](src/main/java/ru/yandex/practicum/filmorate/controller/UserController.java) | Class | Предоставляет HTTP-операции для ресурса `/users` и делегирует обработку пользователей сервису. |
| [`ErrorHandler`](src/main/java/ru/yandex/practicum/filmorate/controller/ErrorHandler.java) | Class | Преобразует предусмотренные исключения в HTTP-ответы с JSON-описанием ошибки и выполняет логирование. |

### Service

| Компонент | Тип | Назначение |
|---|---|---|
| [`FilmService`](src/main/java/ru/yandex/practicum/filmorate/service/FilmService.java) | Class | Управляет операциями с фильмами, проверяет дату выхода и ID при обновлении. |
| [`UserService`](src/main/java/ru/yandex/practicum/filmorate/service/UserService.java) | Class | Управляет операциями с пользователями, нормализует отображаемое имя и проверяет ID при обновлении. |

### Storage

| Компонент | Тип | Назначение |
|---|---|---|
| [`FilmStorage`](src/main/java/ru/yandex/practicum/filmorate/storage/FilmStorage.java) | Interface | Определяет контракт создания, обновления и получения списка фильмов. |
| [`UserStorage`](src/main/java/ru/yandex/practicum/filmorate/storage/UserStorage.java) | Interface | Определяет аналогичный контракт операций для пользователей. |
| [`InMemoryFilmStorage`](src/main/java/ru/yandex/practicum/filmorate/storage/inmemory/InMemoryFilmStorage.java) | Class | Хранит фильмы в `LinkedHashMap`, назначает ID и реализует контракт `FilmStorage`. |
| [`InMemoryUserStorage`](src/main/java/ru/yandex/practicum/filmorate/storage/inmemory/InMemoryUserStorage.java) | Class | Хранит пользователей в `LinkedHashMap`, назначает ID и реализует контракт `UserStorage`. |

### Exception

| Компонент | Тип | Назначение |
|---|---|---|
| [`ValidationException`](src/main/java/ru/yandex/practicum/filmorate/exception/ValidationException.java) | Class | Сигнализирует о нарушении бизнес-правил приложения. |
| [`NotFoundException`](src/main/java/ru/yandex/practicum/filmorate/exception/NotFoundException.java) | Class | Сигнализирует об отсутствии сущности при обновлении. |

<a name="class-diagram"></a>
## Диаграмма классов

<details>
<summary><strong>Доменная модель, сервисы и контракты хранения (UML)</strong></summary>

```mermaid
classDiagram
    direction TB

    class Film {
        -int id
        -String name
        -String description
        -LocalDate releaseDate
        -int duration
    }

    class User {
        -int id
        -String email
        -String login
        -String name
        -LocalDate birthday
    }

    class FilmController {
        -FilmService filmService
        +create(Film film) Film
        +update(Film film) Film
        +getAll() List~Film~
    }

    class UserController {
        -UserService userService
        +create(User user) User
        +update(User user) User
        +getAll() List~User~
    }

    class FilmService {
        -FilmStorage filmStorage
        +create(Film film) Film
        +update(Film film) Film
        +findAll() List~Film~
        -validateId(int id) void
        -validateReleaseDate(LocalDate releaseDate) void
    }

    class UserService {
        -UserStorage userStorage
        +create(User user) User
        +update(User user) User
        +findAll() List~User~
        -validateId(int id) void
        -normalizeName(User user) void
    }

    class FilmStorage {
        <<interface>>
        +create(Film film) Film
        +update(Film film) Optional~Film~
        +findAll() List~Film~
    }

    class UserStorage {
        <<interface>>
        +create(User user) User
        +update(User user) Optional~User~
        +findAll() List~User~
    }

    class InMemoryFilmStorage {
        -int nextId
        +create(Film film) Film
        +update(Film film) Optional~Film~
        +findAll() List~Film~
    }

    class InMemoryUserStorage {
        -int nextId
        +create(User user) User
        +update(User user) Optional~User~
        +findAll() List~User~
    }

    FilmController --> FilmService
    UserController --> UserService
    FilmService --> FilmStorage
    UserService --> UserStorage
    FilmStorage <|.. InMemoryFilmStorage
    UserStorage <|.. InMemoryUserStorage
    FilmStorage ..> Film : contract
    UserStorage ..> User : contract
    InMemoryFilmStorage --> Film : stores
    InMemoryUserStorage --> User : stores
```

Диаграмма показывает основные поля, публичные операции, выборочные приватные методы и зависимости. Сгенерированные Lombok конструкторы и аксессоры, технические поля и второстепенные зависимости опущены для читаемости.

</details>

<details>
<summary><strong>Обработка ошибок (UML)</strong></summary>

```mermaid
classDiagram
    class RuntimeException
    class ValidationException
    class NotFoundException
    class FilmService
    class UserService
    class ErrorHandler

    RuntimeException <|-- ValidationException
    RuntimeException <|-- NotFoundException
    FilmService ..> ValidationException : throws
    FilmService ..> NotFoundException : throws
    UserService ..> ValidationException : throws
    UserService ..> NotFoundException : throws
    ErrorHandler ..> ValidationException : handles
    ErrorHandler ..> NotFoundException : handles
```

`ErrorHandler` также обрабатывает исключения Spring MVC `MethodArgumentNotValidException` и `HttpMessageNotReadableException`.

</details>

---

<a name="getting-started"></a>
## Запуск приложения

### Системные требования

- JDK 21.
- Apache Maven.
- Git для клонирования репозитория.
- Свободный порт 8080 для запуска с настройками по умолчанию.

Отдельная база данных, внешние сервисы и переменные окружения не требуются.

### Клонирование

Реализация текущего этапа находится в ветке `controllers-films-users` до её интеграции в `main`.

```bash
git clone --branch controllers-films-users https://github.com/kemuri-ni-deteitta/java-filmorate.git
cd java-filmorate
```

После интеграции изменений в `main` достаточно обычного клонирования репозитория без параметра `--branch`.

### Запуск через Maven

Из корневого каталога проекта:

```bash
mvn spring-boot:run
```

Альтернативный вариант — собрать исполняемый JAR и запустить его:

```bash
mvn clean package
java -jar target/filmorate-0.0.1-SNAPSHOT.jar
```

После запуска можно проверить доступность API:

```bash
curl -i http://localhost:8080/films
```

Ожидаемый результат на пустом хранилище — `200 OK` и тело ответа `[]`.

<details>
<summary><strong>Запуск в IntelliJ IDEA</strong></summary>

1. Открыть корневой каталог проекта как Maven-проект.
2. Установить Project SDK 21 и дождаться загрузки зависимостей.
3. Открыть класс `ru.yandex.practicum.filmorate.FilmorateApplication`.
4. Запустить метод `main` с JDK 21 и рабочим каталогом проекта.
5. Если IDE не распознаёт методы, сгенерированные Lombok, проверить поддержку Lombok и настройки Annotation Processing.

</details>

<a name="testing"></a>
## Тестирование

Проверки разделены по уровням приложения: ограничения моделей, операции хранилищ, бизнес-логика сервисов и HTTP-контракт.

| Уровень | Инструменты | Проверяемые сценарии |
|---|---|---|
| Model | JUnit 5, Jakarta Validator | Обязательные поля, границы длины описания, продолжительность, email, логин и дата рождения |
| Storage | JUnit 5 | Назначение ID, порядок добавления, замена существующих объектов, отсутствие неизвестной записи, неизменяемость списка |
| Service | JUnit 5, In-memory хранилища | Допустимые даты, нормализация имени, проверка ID и обработка отсутствующих сущностей |
| Controller | Spring Boot Test, MockMvc | Создание, обновление, получение списков, HTTP-статусы и JSON-ответы при ошибках |
| Application | Spring Boot Test | Загрузка контекста приложения |
| API | Postman | Позитивные и негативные сценарии запросов к запущенному серверу |

В репозитории предусмотрено **74 запуска JUnit-тестов** с учётом отдельных наборов данных параметризованных тестов. Это количество определяется по исходному коду, а не по отчёту об успешном выполнении.

### Запуск автоматизированных тестов

```bash
mvn clean test
```

Выполнение полного Maven lifecycle до стадии проверки:

```bash
mvn clean verify
```

### Проверка REST API через Postman

1. Запустить приложение с пустыми In-memory хранилищами.
2. Импортировать коллекцию `controllers-films-users`, предоставляемую для проверки этапа курса.
3. Запустить все запросы коллекции в Collection Runner с одной итерацией.

Результат локального запуска Postman-коллекции: **59 из 59 проверок успешно пройдены** (16 HTTP-запросов). Результат подтверждён отчётом Collection Runner; он не является процентом покрытия Java-кода.

### Continuous Integration

В репозитории настроен workflow [Films API Tests](.github/workflows/api-tests.yml), запускаемый по событию `pull_request`. Он вызывает переиспользуемый workflow Яндекс Практикума для автоматизированной проверки проекта. Актуальный статус конкретного запуска доступен во вкладке [Actions](https://github.com/kemuri-ni-deteitta/java-filmorate/actions).

<a name="skills"></a>
## Полученные навыки

| Направление | Практические навыки и их применение |
|---|---|
| Core Java | ООП, интерфейсы, Generics, исключения, работа с `Optional` и `LocalDate` |
| Collections Framework | Хранение сущностей по ID в `LinkedHashMap`, обновление записей и возврат неизменяемых списков |
| Stream API | Преобразование, удаление дубликатов, сортировка и объединение сообщений валидации |
| Spring Boot и IoC | Создание компонентов, запуск контекста, автоконфигурация и constructor-based Dependency Injection |
| Spring MVC и REST | Маршрутизация через аннотации, HTTP-методы, коды ответа, сериализация и десериализация JSON |
| Валидация и обработка ошибок | Bean Validation, бизнес-ограничения, пользовательские исключения и глобальный обработчик |
| Архитектура | Разделение ответственности между слоями, контракты хранения и проектирование зависимостей |
| Логирование | SLF4J, уровни INFO и WARN, параметризованные сообщения |
| Тестирование | JUnit 5, параметризованные тесты, MockMvc и Postman; проверки позитивных, негативных и граничных сценариев |
| Инженерный процесс | Анализ требований, проектирование архитектуры, поэтапные коммиты, работа с Maven и настройкой CI |

<a name="limitations"></a>
## Ограничения текущей реализации

Проект охватывает начальный этап разработки Filmorate:

- Данные хранятся в оперативной памяти и теряются при перезапуске приложения.
- Хранилища не обеспечивают потокобезопасность операций при конкурентном доступе.
- Модели являются изменяемыми объектами и используются непосредственно в API без отдельного слоя DTO.
- Реализованы только создание, обновление и получение списков; получение отдельной сущности по ID и удаление отсутствуют.
- Лайки, друзья, рейтинги, рекомендации, авторизация и постоянная база данных не входят в реализованный функционал этого этапа.

