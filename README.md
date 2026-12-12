# MillShift

[![Скачать APK версии 1.0.0](https://img.shields.io/badge/Скачать_APK-v1.0.0-104B40?style=for-the-badge&logo=android&logoColor=A8EDC7)](https://github.com/Dvulistnik/MillShift/releases/download/v1.0.0/MillShift-1.0.0.apk)

Android 10 и выше · [Описание релиза](https://github.com/Dvulistnik/MillShift/releases/tag/v1.0.0)

MillShift — учебное Android-приложение для учёта выпуска офсетной бумаги.
Оператор выбирает производственный заказ, вводит объём партии и результаты
измерений. В выполнение плана попадают только партии, прошедшие проверку качества.

Проект создан для самостоятельного изучения ABAP на примере производственного
учёта. Проверка качества выполняется на устройстве без подключения к SAP ERP.
Заказы и допуски приведены для демонстрации.

## Скриншоты

| Заказы на смену | Карточка заказа | Влажность выше нормы |
|:---:|:---:|:---:|
| [![Выполнение плана смены и список заказов](docs/screenshots/shift-orders.jpg)](docs/screenshots/shift-orders.jpg) | [![Заказ № 100045 и допуски для бумаги 80 г/м²](docs/screenshots/order-details.jpg)](docs/screenshots/order-details.jpg) | [![Влажность 7,8 % превышает верхнюю границу 7 %](docs/screenshots/moisture-deviation.jpg)](docs/screenshots/moisture-deviation.jpg) |

| Партия в пределах нормы | История партий | Заказ выполнен |
|:---:|:---:|:---:|
| [![После приёмки будет выпущено 104 из 120 т](docs/screenshots/batch-approval.jpg)](docs/screenshots/batch-approval.jpg) | [![Одна партия принята, другая на проверке](docs/screenshots/batch-history.jpg)](docs/screenshots/batch-history.jpg) | [![Принято 120 т, план выполнен на 100 %](docs/screenshots/completed-order.jpg)](docs/screenshots/completed-order.jpg) |

## Пример работы

В заказе **№ 100045** запланировано 120 т бумаги плотностью 80 г/м².
Уже принято 94 т. Чтобы увидеть, как качество влияет на выполнение плана,
откройте заказ и нажмите **«Новая партия»**.

Введите объём **10 т**, массу 1 м² **81 г** и толщину **105 мкм**.
Зарегистрируйте две партии с разной влажностью. Допустимый диапазон для этого заказа — от 4,5 до 7 % включительно.

| Влажность | Действие после проверки | Статус партии | Выполнение плана |
|---|---|---|---|
| 7,8 % | Отправить на проверку | На проверке | 94 из 120 т (78,3 %) |
| 6,0 % | Зарегистрировать выпуск | Принята | 104 из 120 т (86,7 %) |

Обе партии появятся в истории заказа. Чтобы завершить заказ, как на последнем
скриншоте, зарегистрируйте ещё **16 т** с теми же показателями качества,
что и у второй партии.

История хранится в памяти до конца сеанса. Партии со статусом «На проверке»
остаются в приложении и никуда не отправляются.

## Где используется ABAP

В классе [ZCL_PRODUCTION_ORDER](abap/src/zcl_production_order.clas.abap)
метод `get_orders` формирует список заказов, а `get_specification` находит
допуски по номинальной массе квадратного метра бумаги.
Метод `validate_batch` проверяет массу, толщину и влажность и возвращает
список всех отклонений. Интерфейс подсвечивает соответствующие строки.

При регистрации [ShiftSession](server/src/main/java/com/dvulist/millshift/server/ShiftSession.kt)
на Kotlin повторно вызывает проверку, сохраняет партию в истории и обновляет
принятый объём, если список отклонений пуст.

## Архитектура

Стрелки показывают прямые зависимости Gradle-модулей.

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

Интерфейс в `app` построен на Jetpack Compose и Navigation 3.
На время каждого запроса приложение запускает локальный Ktor-сервер
на устройстве. Модуль `client` обращается к нему по HTTP через `127.0.0.1`.
Общие модели запросов и ответов хранятся в `contract`. Они доступны
в `app` через зависимость `api(projects.contract)` в `client` и `server`.

Модуль `server` определяет интерфейс для выполнения ABAP.
Модуль `abap-runtime` реализует его с помощью AndroidX JavaScriptEngine,
а `app` передаёт эту реализацию серверу при запуске.

При сборке Gradle запускает `npm ci` и транспиляцию ABAP в JavaScript.
Затем esbuild объединяет полученный код, `@abaplint/runtime` и
[функции для вызова из Kotlin](abap/bridge.mjs) в файл `millshift.js`,
который включается в APK.

## Сборка и запуск

1. Установите Android Studio, Android SDK Platform 37.1 и Node.js с npm.
   Команды `node` и `npm` должны быть доступны в `PATH`.
2. Откройте корень проекта в Android Studio и дождитесь синхронизации Gradle.
3. Запустите конфигурацию `app` на устройстве или эмуляторе с Android 10+
   (API 29). Для выполнения JavaScript нужен WebView с поддержкой
   `JavaScriptSandbox` и `JS_FEATURE_PROMISE_RETURN`.

Сборка и локальные тесты из корня проекта в PowerShell

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
npm.cmd --prefix abap test
```

Первая команда собирает APK и запускает модульные тесты приложения.
Вторая проверяет правила качества после транспиляции ABAP, включая
граничные значения и несколько одновременных отклонений.

## Лицензия

[Apache License 2.0](LICENSE)
