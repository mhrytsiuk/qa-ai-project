---
paths:
  - "src/test/java/lnu/edu/ua/pages/**/*.java"
  - "src/test/java/lnu/edu/ua/ui/**/*.java"
---

# Правила для UI-автотестів (Selenium + Page Object Model)

1. **Page Object Model (POM)**:
    - Кожна сторінка вебзастосунку описується окремим класом у пакеті `lnu.edu.ua.pages`, успадкованим від `BasePage`.
    - Усі локатори (`By`) оголошуються як `private final` поля відповідного Page Object класу.
    - Тестові класи (`lnu.edu.ua.ui.*`) не мають містити жодного `By.*` або прямого виклику `driver.findElement(...)`.

2. **Пріоритет локаторів**:
    - Пріоритет 1: стабільні атрибути `data-test` (`By.cssSelector("[data-test='...']")`) або `By.id(...)`.
    - Пріоритет 2: компактні CSS-селектори.
    - Пріоритет 3: відносний XPath (наприклад, `//div[@data-test='inventory-item-name' and text()='...']`).
    - **Суворо заборонено**: абсолютні XPath-шляхи (`/html/body/...`) та індексні ланцюжки (`div[3]/span[2]`).

3. **Очікування та стабільність**:
    - **Заборонено** `Thread.sleep()`.
    - Уся взаємодія з DOM має виконуватися через обгортки `BasePage` на основі `WebDriverWait` з ігноруванням `StaleElementReferenceException`.
    - Під час переходів між сторінками SPA обов’язково викликати `waitUntilLoaded()` із перевіркою URL та унікального елемента цільової сторінки.
