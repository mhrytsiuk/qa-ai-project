# AI-Native QA Repository (`qa-ai-project`)

Репозиторій із вбудованою ШІ-системою для підтримки повного циклу QA-автоматизації на стеку **Java 17 + Maven + Selenium WebDriver + RestAssured + JUnit 5 + Allure**.

## Архітектура ШІ-системи

```mermaid
flowchart LR
    Dev[QA Engineer] --> Cmd["/gen-test · /review-qa · /analyze-fail"]
    Cmd --> Ctx["CLAUDE.md + .claude/rules/"]
    Cmd --> Skills[".claude/skills/ (test-design, failure-triage, bdd-gherkin)"]
    Cmd --> Agents["Subagents (qa-reviewer / test-writer)"]
    Agents --> Pre["PreToolUse: block_secrets.py"]
    Pre --> Code["Pages + UI/API Tests"]
    Code --> Post["PostToolUse: lint_and_check.py + Checkstyle"]
    Post --> Stop["Stop: run_affected_tests.sh"]
    Stop --> Report["Allure Report + CI/CD"]
```

## Компоненти AI-інфраструктури
- **Контекст і правила**: `CLAUDE.md`, `.claude/rules/ui-selenium-pom.md`, `.claude/rules/api-restassured.md`, `.claude/rules/reporting-logging.md`.
- **Скіли**: `test-design`, `failure-triage`, `bdd-gherkin`.
- **Кастомні команди**: `/gen-test`, `/review-qa`, `/analyze-fail`.
- **Субагенти**: `qa-reviewer` (read-only) та `test-writer` (read/write/bash).
- **Хуки-запобіжники**: `block_secrets.py`, `lint_and_check.py`, `run_affected_tests.sh`.
- **MCP**: `.mcp.json` (Playwright DOM inspection + GitHub MCP без секретів).
- **CI/CD**: `Dockerfile` + `.github/workflows/ci.yml`.

## 1. Встановлення залежностей
Переконайтеся, що встановлено **JDK 17**, **Maven**, **Python 3** та **Allure CLI**.
```bash
mvn clean test-compile
chmod +x .claude/hooks/*.py .claude/hooks/*.sh
```

## 2. Запуск автотестів та перевірки якості
```bash
mvn clean checkstyle:check test -Dheadless=true
```

## 3. Перевірка детермінованих хуків локально
```bash
# 1. Тест блокування секрету (очікується exit code 2)
echo '{"tool_name":"Write","tool_input":{"file_path":"ApiTest.java","content":"String api_key = \"sk-1234567890abcdefghij9999\";"}}' \
  | python3 .claude/hooks/block_secrets.py

# 2. Тест перевірки антипатернів і Checkstyle
python3 .claude/hooks/lint_and_check.py src/test/java/lnu/edu/ua/ui/SwagLabsUiTest.java

# 3. Тест хука верифікації
bash .claude/hooks/run_affected_tests.sh UsersApiTest
```

## 4. Перегляд звіту Allure
```bash
allure serve allure-results
```

## 5. Запуск у Docker
```bash
docker build -t qa-ai-project .
docker run --rm -v "$(pwd)/allure-results:/app/allure-results" qa-ai-project
```
