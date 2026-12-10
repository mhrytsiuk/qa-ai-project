package lnu.edu.ua.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

public class CartPage extends BasePage {
    private final By cartItemNames = By.cssSelector("[data-test='inventory-item-name']");
    private final By checkoutButton = By.id("checkout");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public CartPage waitUntilLoaded() {
        waitForUrlContains("cart.html");
        find(checkoutButton);
        return this;
    }

    @Step("Отримання переліку товарів у кошику")
    public List<String> getCartItemNames() {
        return getTexts(cartItemNames);
    }

    @Step("Натискання кнопки «Checkout»")
    public CheckoutPage clickCheckout() {
        click(checkoutButton);
        return new CheckoutPage(driver).waitStepOneLoaded();
    }
}
