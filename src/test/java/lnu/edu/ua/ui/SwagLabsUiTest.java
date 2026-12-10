package lnu.edu.ua.ui;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import lnu.edu.ua.pages.CartPage;
import lnu.edu.ua.pages.CheckoutPage;
import lnu.edu.ua.pages.InventoryPage;
import lnu.edu.ua.pages.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("AI-Native QA Framework")
@Feature("UI-автотести Swag Labs")
public class SwagLabsUiTest extends BaseUiTest {
    private static final String DEMO_USER = "standard_user";
    private static final String DEMO_PASS = System.getenv().getOrDefault("SWAG_DEMO_PASS", "secret_sauce");

    @Test
    @Story("Повний цикл покупки")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("UI-01: Успішний E2E-цикл покупки товару «Sauce Labs Backpack»")
    @Description("Перевірка входу, додавання товару, валідації кошика та оформлення замовлення через POM.")
    public void testFullCheckoutFlow() {
        logger.info("Starting E2E checkout flow test");
        LoginPage loginPage = new LoginPage(driver).open();
        InventoryPage inventoryPage = loginPage.loginAs(DEMO_USER, DEMO_PASS);
        assertEquals("Products", inventoryPage.getTitleText());

        inventoryPage.addProductToCart("Sauce Labs Backpack");
        assertEquals("1", inventoryPage.getCartBadgeCount());

        CartPage cartPage = inventoryPage.openCart();
        assertTrue(cartPage.getCartItemNames().contains("Sauce Labs Backpack"));

        CheckoutPage checkoutPage = cartPage.clickCheckout()
                .fillShippingInfo("Maksym", "Bondar", "79000")
                .clickContinue()
                .clickFinish();

        assertEquals("Thank you for your order!", checkoutPage.getCompleteHeader());
    }

    @Test
    @Story("Сортування каталогу")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("UI-02: Перевірка сортування товарів за зростанням ціни (Low to High)")
    @Description("Перевіряє, що ціни товарів у каталозі впорядковані за зростанням після сортування.")
    public void testSortPricesLowToHigh() {
        logger.info("Starting catalog price sorting test");
        InventoryPage inventoryPage = new LoginPage(driver)
                .open()
                .loginAs(DEMO_USER, DEMO_PASS)
                .sortBy("lohi");

        List<Double> actualPrices = inventoryPage.getProductPrices();
        List<Double> expectedPrices = new ArrayList<>(actualPrices);
        Collections.sort(expectedPrices);

        assertEquals(expectedPrices, actualPrices);
    }

    @ParameterizedTest(name = "Негативний вхід: user=''{0}'' -> очікувана помилка ''{2}''")
    @CsvSource({
            "locked_out_user, secret_sauce, Sorry, this user has been locked out.",
            "standard_user, wrong_pass, Username and password do not match",
            "'', secret_sauce, Username is required"
    })
    @Story("Негативна авторизація")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("UI-03: Параметризована перевірка помилок авторизації")
    @Description("Перевіряє коректні повідомлення про помилку для невалідних та заблокованих облікових записів.")
    public void testInvalidLoginScenarios(String username, String password, String expectedError) {
        logger.info("Testing negative login scenario for user: {}", username);
        LoginPage loginPage = new LoginPage(driver).open();
        loginPage.enterUsername(username);
        loginPage.enterPassword(password);
        loginPage.clickLogin();

        assertTrue(loginPage.getErrorMessage().contains(expectedError));
    }
}
