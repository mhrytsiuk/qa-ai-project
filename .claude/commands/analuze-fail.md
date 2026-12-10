---
description: Тріаж падіння автотесту за логом Maven/JUnit або звітом Allure із класифікацією причини та Jira Bug Report.
argument-hint: <текст логу або шлях до файлу звіту>
---

# Команда /analyze-fail

Джерело помилки: `$ARGUMENTS`

## Порядок виконання
1. Якщо передано шлях до файлу (наприклад, `target/surefire-reports/*.txt` або `allure-results/*.json`) — прочитай його вміст; якщо передано лог текстом — проаналізуй його безпосередньо.
2. Застосуй інструкції зі скілу `.claude/skills/failure-triage/SKILL.md`.
3. Прочитай відповідний тестовий клас і Page Object / API-клас у репозиторії для перевірки контексту.
4. Видай структурований вердикт (`Product Bug` / `Test Automation Issue` / `Environment Flake`), точний план виправлення та, якщо виявлено дефект продукту, готовий **Jira Bug Report**.
