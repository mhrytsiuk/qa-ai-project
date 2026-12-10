---
name: bdd-gherkin
description: Перетворення функціональних вимог на читабельні BDD-сценарії мовою Gherkin (.feature) та шаблони кроків для Cucumber-JVM.
---

# BDD Gherkin & Cucumber-JVM Skill

## Умови активації
Активується, коли користувач просить створити `.feature`-сценарій мовою Gherkin, описати поведінку фічі у форматі BDD або згенерувати кроки для Cucumber-JVM.

## Вхідні дані
- Опис функціональності (User Story або вимога).
- Тестові ролі та приклади вхідних даних.

## Послідовність дій
1. Сформулювати заголовок `Feature` у форматі `As a ... / I want ... / So that ...`.
2. Виділити позитивний (`Happy Path`) і негативний сценарії.
3. Якщо сценарій перевіряє кілька наборів даних — застосувати `Scenario Outline` + `Examples`.
4. Написати кроки декларативно (мовою бізнесу, без згадки ID/XPath чи кліків по селекторах) за схемою `Given / When / And / Then`.
5. Згенерувати відповідний скелет класу кроків Java (`@Given`, `@When`, `@Then`) із делегуванням дій у Page Object класи проєкту.

## Шаблон результату
1. Вміст файлу `src/test/resources/features/<feature_name>.feature`.
2. Скелет класу `src/test/java/lnu/edu/ua/steps/<FeatureName>Steps.java` без локаторів та `Thread.sleep()`.
