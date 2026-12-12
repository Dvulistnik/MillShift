# MillShift

Демонстрационное Android-приложение для учёта выпуска
продукции на целлюлозно-бумажном предприятии.

## Цель проекта

Проект создан в рамках самостоятельного изучения языка
ABAP и принципов разработки корпоративных информационных
систем на примере производственного учёта.

## Функциональность

- Просмотр производственных заказов.
- Регистрация выпуска продукции.
- Расчёт выполнения производственного плана.

## Технологии

- Kotlin
- Jetpack Compose
- Ktor
- ABAP
- abaplint Transpiler
- AndroidX JavaScriptEngine

## Планируемая архитектура

Стрелки показывают зависимости Gradle-модулей.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    class App["app"]
    class Client["client"]
    class Server["server"]
    class Contract["contract"]
    class AbapRuntime["abap-runtime"]

    App ..> Client
    App ..> Server
    App ..> AbapRuntime
    Client ..> Contract
    Server ..> Contract
    AbapRuntime ..> Server
```

Во время работы приложения `client` обращается к `server` по HTTP
через локальный интерфейс устройства. Общие модели запросов и ответов
хранятся в `contract`.

Модуль `server` определяет интерфейс для выполнения ABAP.
Модуль `abap-runtime` реализует его с помощью AndroidX JavaScriptEngine,
а `app` передаёт эту реализацию серверу при запуске.

## Особенности реализации

Приложение работает автономно. Серверная часть запускается
непосредственно на Android-устройстве.

Бизнес-логика написана на ABAP и транспилируется
в JavaScript для локального исполнения.

Проект не требует подключения к SAP ERP.

## Лицензия

Apache License 2.0
