package lnu.edu.ua.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

public class InventoryPage extends BasePage {
    private final By pageTitle = By.cssSelector("[data-test='title']");
    private final By sortDropdown = By.cssSelector("[data-test='product-sort-container']");
    private final By productPrices = By.cssSelector("[data-test='inventory-item-price']");
    private final By cartBadge = By.cssSelector("[data-test='shopping-cart-badge']");
    private final By cartLink = By.cssSelector("[data-test='shopping-cart-link']");

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    public InventoryPage waitUntilLoaded() {
        waitForUrlContains("inventory.html");
        find(sortDropdown);
        return this;
    }

    @Step("Отримання заголовка каталогу товарів")
    public String getTitleText() {
        return getText(pageTitle);
    }

    @Step("Сортування товарів за параметром «{sortValue}»")
    public InventoryPage sortBy(String sortValue) {
        selectByValue(sortDropdown, sortValue);
        return this;
    }

    @Step("Отримання списку цін товарів у каталозі")
    public List<Double> getProductPrices() {
        return getTexts(productPrices).stream()
                .map(text -> Double.parseDouble(text.replace("$", "").trim()))
                .toList();
    }

    @Step("Додавання товару «{productName}» до кошика")
    public InventoryPage addProductToCart(String productName) {
        String slug = productName.toLowerCase().replace(" ", "-");
        click(By.id("add-to-cart-" + slug));
        return this;
    }

    @Step("Перевірка лічильника товарів на іконці кошика")
    public String getCartBadgeCount() {
        return getText(cartBadge);
    }

    @Step("Перехід до сторінки кошика")
    public CartPage openCart() {
        click(cartLink);
        return new CartPage(driver).waitUntilLoaded();
    }
}
