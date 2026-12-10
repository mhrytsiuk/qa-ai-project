---
description: Генерація автоматизованого UI, API або BDD тесту згідно з правилами репозиторію та параметризацією.
argument-hint: <вимога, ендпоінт або назва сторінки>
---

# Команда /gen-test

Вхідний запит користувача: `$ARGUMENTS`

## Порядок виконання
1. Проаналізуй вхідний запит і визнач тип тесту:
    - **UI-тест** → прочитай `.claude/rules/ui-selenium-pom.md` та `.claude/rules/reporting-logging.md`.
    - **API-тест** → прочитай `.claude/rules/api-restassured.md` та `.claude/rules/reporting-logging.md`.
    - **BDD-сценарій** → застосуй скіл `.claude/skills/bdd-gherkin/SKILL.md`.
2. Застосуй скіл `.claude/skills/test-design/SKILL.md`, щоб визначити позитивні й негативні набори даних для `@ParameterizedTest` (`@CsvSource`).
3. Перевір наявні Page Object класи у `src/test/java/lnu/edu/ua/pages/` — за потреби розшир їх методами з `@Step`, не дублюючи код.
4. Додай тестовий метод у відповідну директорію (`src/test/java/lnu/edu/ua/ui/` або `src/test/java/lnu/edu/ua/api/`):
    - Додай `@Story`, `@Severity`, `@DisplayName`, `@Description`.
    - Використовуй `SLF4J Logger`, явні очікування та чіткі assertions.
    - Не додавай локатори в тести, `Thread.sleep()`, star-імпорти чи захардкоджені секрети.
5. Запусти перевірку: `mvn checkstyle:check test -Dtest=<НазваКласу> -Dheadless=true` і надай короткий звіт про додані тести та результат запуску.
