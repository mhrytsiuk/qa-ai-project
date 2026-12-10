# QA Automation Repository Context (AI-Native QA)

## Огляд проєкту
Репозиторій містить автоматизований тестовий фреймворк на базі **Java 17 + Maven** для тестування:
- **UI**: інтернет-магазин Swag Labs (`https://www.saucedemo.com/`) — Selenium WebDriver 4 + Page Object Model.
- **REST API**: JSONPlaceholder (`https://jsonplaceholder.typicode.com`) — RestAssured 5.
- **Тестовий раннер і звітність**: JUnit 5 (Jupiter), Allure Framework (`allure-junit5` + AspectJ), SLF4J + Logback.
- **Контроль якості**: Maven Checkstyle Plugin (`checkstyle.xml`).

## Структура репозиторію
- `src/test/java/lnu/edu/ua/config/` — фабрика WebDriver (`DriverFactory`).
- `src/test/java/lnu/edu/ua/pages/` — Page Object класи (`BasePage`, `LoginPage`, `InventoryPage`, `CartPage`, `CheckoutPage`).
- `src/test/java/lnu/edu/ua/ui/` — UI-тести (`BaseUiTest`, `SwagLabsUiTest`).
- `src/test/java/lnu/edu/ua/api/` — API-тести (`UsersApiTest`).
- `src/test/resources/logback-test.xml` — конфігурація логування.
- `.claude/rules/` — контекстні правила для UI, API та звітності.
- `.claude/skills/` — модульні QA-скіли (`test-design`, `failure-triage`, `bdd-gherkin`).
- `.claude/commands/` — кастомні slash-команди (`/gen-test`, `/review-qa`, `/analyze-fail`).
- `.claude/agents/` — субагенти (`qa-reviewer`, `test-writer`).
- `.claude/hooks/` — детерміновані скрипти перевірок безпеки, якості та верифікації.

## Основні команди
- Статичний аналіз коду: `mvn checkstyle:check`
- Запуск усіх тестів (headless): `mvn clean checkstyle:check test -Dheadless=true`
- Запуск лише UI-тестів: `mvn test -Dtest=SwagLabsUiTest -Dheadless=true`
- Запуск лише API-тестів: `mvn test -Dtest=UsersApiTest`
- Генерація й перегляд звіту Allure: `allure serve allure-results`
- Запуск у Docker: `docker build -t qa-ai-project . && docker run --rm -v "$(pwd)/allure-results:/app/allure-results" qa-ai-project`

## Глобальні обмеження
1. **Заборонено** використовувати `Thread.sleep()` у будь-яких тестах або Page Object класах.
2. **Заборонено** зберігати локатори (`By.*`) усередині тестових класів (`src/test/java/lnu/edu/ua/ui/`).
3. **Заборонено** хардкодити секрети, API-ключі, токени або приватні ключі в коді чи конфігураціях.
4. **Заборонено** `System.out.println` — використовуйте `SLF4J Logger`.
5. Увесь Java-код має проходити `mvn checkstyle:check` з `0 violations` (без star-імпортів, довжина рядка <= 120, без зайвих inline-коментарів).
6. Усі тести мають бути незалежними й стабільно проходити при багаторазовому запуску.
