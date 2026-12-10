---
name: failure-triage
description: Аналіз логів падіння JUnit/Maven Surefire або звітів Allure, класифікація першопричини та оформлення баг-репорту за шаблоном Jira.
---

# Failure Triage & Bug Report Skill

## Умови активації
Активується під час аналізу стектрейсів, файлів із `target/surefire-reports/`, JSON-результатів `allure-results/` або виклику команди `/analyze-fail`.

## Вхідні дані
- Текст помилки, стектрейс консолі Maven/JUnit або шлях до файлу звіту.
- Контекст коду впалого тесту та відповідного Page Object (читається з репозиторію).

## Послідовність дій
1. Визначити точний тестовий метод, рядок коду, тип винятку та очікуване/фактичне значення.
2. Перевірити код тесту й відповідного Page Object або API-клієнта в репозиторії.
3. Класифікувати першопричину за однією з трьох категорій:
    - **Product Bug** — порушення бізнес-логіки, невірний статус-код/розрахунок, регресія UI.
    - **Test Automation Issue** — застарілий локатор, відсутність явного очікування (`StaleElementReferenceException`, race condition у SPA), некоректний assert.
    - **Environment Flake** — мережевий таймаут, недоступність зовнішнього сервера (`502/503`), падіння `chromedriver` у контейнері.
4. Якщо це `Test Automation Issue` або `Environment Flake` — сформувати конкретний патч виправлення.
5. Якщо це `Product Bug` (або користувач просить баг-репорт) — оформити звіт за стандартом Jira.

## Шаблон результату
```markdown
## Вердикт тріажу
- **Тест:** `<ClassName>.<methodName>`
- **Категорія причини:** `Product Bug` | `Test Automation Issue` | `Environment Flake`
- **Першопричина (Root Cause):** стисле технічне пояснення.
- **Рекомендована дія:** конкретне виправлення коду або створення тікета.

## Jira Bug Report
- **Summary:** [Модуль] Короткий опис дефекту
- **Environment:** OS / Browser / Java / Build info
- **Severity:** Blocker | Critical | Major | Minor | Trivial
- **Priority:** High | Medium | Low
- **Preconditions:** ...
- **Steps to Reproduce:**
  1. ...
  2. ...
- **Actual Result:** ...
- **Expected Result:** ...
- **Attachments / Evidence:** витяг логу або шлях до скріншоту Allure
