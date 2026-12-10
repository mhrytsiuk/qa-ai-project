# Proof of Work: Демонстрація роботи AI-Native QA системи

Цей документ містить практичні підтвердження роботи налаштованих команд, скілів та детермінованих хуків у репозиторії.

---

## 1. Виклик кастомної команди `/gen-test`

**Запит:**
```text
/gen-test Негативні сценарії авторизації Swag Labs (заблокований користувач, неправильний пароль, порожній логін)
```

**Результат роботи агента (із урахуванням `.claude/rules/ui-selenium-pom.md` та `.claude/rules/reporting-logging.md`):**
- Агент автоматично використав існуючий клас `LoginPage` без додавання локаторів у тест.
- Згенеровано параметризований тест `SwagLabsUiTest.testInvalidLoginScenarios(...)` із `@CsvSource` (3 набори даних), `@Story`, `@Severity(CRITICAL)` та логуванням через `SLF4J`.
- Автоматично виконано верифікацію `mvn checkstyle:check test -Dtest=SwagLabsUiTest -Dheadless=true` (`0 Checkstyle violations`, усі сценарії `PASSED`).

---

## 2. Спрацювання детермінованих хуків-запобіжників

### 2.1. Блокування захардкодженого секрету (`PreToolUse` → `block_secrets.py`)

**Команда перевірки:**
```bash
echo '{"tool_name":"Write","tool_input":{"file_path":"src/test/java/lnu/edu/ua/api/UsersApiTest.java","content":"String api_key = \"sk-1234567890abcdefghij9999\";"}}' \
  | python3 .claude/hooks/block_secrets.py
```

**Вивід хука (exit code `2` — операцію заблоковано до запису файлу):**
```text
[SECURITY GUARDRAIL BLOCKED] Potential secret in src/test/java/lnu/edu/ua/api/UsersApiTest.java: OpenAI/Stripe-style API key, Hardcoded secret/API key assignment
Use environment variables (System.getenv) instead of hardcoded secrets.
```

### 2.2. Блокування `Thread.sleep()` та локатора в тесті (`PostToolUse` → `lint_and_check.py`)

**Команда перевірки (на тимчасовому файлі з антипатерном):**
```bash
printf 'package lnu.edu.ua.ui;\nclass BadTest { void f() throws Exception { Thread.sleep(2000); } }\n' > /tmp/BadUiTest.java
python3 .claude/hooks/lint_and_check.py /tmp/BadUiTest.java
rm -f /tmp/BadUiTest.java
```

**Вивід хука (exit code `2`):**
```text
[QUALITY HOOK FAILED] QA anti-patterns detected:
  - /tmp/BadUiTest.java:2: Forbidden Thread.sleep() detected; use WebDriverWait in BasePage.
```

---

## 3. Результат роботи скілу `test-design`

**Вхідна вимога:** *Поле «Поштовий індекс» на сторінці Checkout приймає рівно 5 цифр (діапазон від `10000` до `99999`).*

### Класи еквівалентності (EP)
| Параметр | Клас | Тип | Тестове значення | Очікуваний результат |
| :--- | :--- | :--- | :--- | :--- |
| Postal Code | 5 цифр у межах 10000–99999 | Valid | `79000` | Перехід до Checkout: Overview |
| Postal Code | Менше 5 цифр | Invalid | `7900` | Помилка формату індексу |
| Postal Code | Більше 5 цифр | Invalid | `790001` | Помилка формату індексу |
| Postal Code | Нечислові символи | Invalid | `LVIV!` | Помилка: дозволені лише цифри |
| Postal Code | Порожнє поле | Invalid | `""` | `Error: Postal Code is required` |

### Аналіз граничних значень (BVA)
| Межа | Значення | Тип | Очікуваний результат |
| :--- | :--- | :--- | :--- |
| `Min - 1` | `9999` | Invalid | Помилка валідації |
| `Min` | `10000` | Valid | Успішне прийняття |
| `Max` | `99999` | Valid | Успішне прийняття |
| `Max + 1` | `100000` | Invalid | Помилка валідації |

---

## 4. Результат роботи скілу `failure-triage` (`/analyze-fail`)

**Вхідний лог падіння:**
```text
BuyingProcessTest.testBuyProductFromProductDetailsPage:239
org.opentest4j.AssertionFailedError: expected: <Sauce Fleece Jacket Labs> but was: <Sauce Backpack Labs>
```

### Вердикт тріажу
- **Тест:** `BuyingProcessTest.testBuyProductFromProductDetailsPage`
- **Категорія причини:** `Test Automation Issue` (гонка станів у React SPA)
- **Першопричина:** Селектор `[data-test='inventory-item-name']` збігається на сторінці каталогу та картці товару; після кліку URL змінився раніше за перемальовування DOM, і `getProductName()` зчитав перший товар каталогу.
- **Рекомендоване виправлення:** Додати у `ProductDetailsPage.waitUntilLoaded()` очікування унікальної кнопки `#back-to-products` перед зчитуванням заголовка.

### Приклад Jira Bug Report (для дефекту продукту)
- **Summary:** `[Checkout] Некоректна сума Item total під час додавання трьох товарів`
- **Environment:** Chrome Headless 158, macOS 15.8 / Debian Bookworm Docker, JDK 17
- **Severity:** Major
- **Priority:** High
- **Preconditions:** Користувач `standard_user` авторизований у Swag Labs.
- **Steps to Reproduce:**
    1. Додати до кошика `Sauce Labs Backpack` ($29.99), `Sauce Labs Bike Light` ($9.99) та `Sauce Labs Bolt T-Shirt` ($15.99).
    2. Перейти до кошика й натиснути `Checkout`.
    3. Заповнити поля доставки валідними даними та натиснути `Continue`.
- **Actual Result:** Поле `Item total` відображає некоректну суму або не оновлюється після видалення позиції.
- **Expected Result:** Поле `Item total` дорівнює точно `$55.97`.
