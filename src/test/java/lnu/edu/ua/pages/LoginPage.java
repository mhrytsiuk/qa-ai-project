package lnu.edu.ua.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    private static final String BASE_URL = "https://www.saucedemo.com/";

    private final By usernameInput = By.id("user-name");
    private final By passwordInput = By.id("password");
    private final By loginButton = By.cssSelector("input[data-test='login-button']");
    private final By errorMessage = By.cssSelector("[data-test='error']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Відкриття сторінки авторизації Swag Labs")
    public LoginPage open() {
        openUrl(BASE_URL);
        return this;
    }

    @Step("Введення логіна «{username}»")
    public LoginPage enterUsername(String username) {
        type(usernameInput, username);
        return this;
    }

    @Step("Введення пароля користувача")
    public LoginPage enterPassword(String password) {
        type(passwordInput, password);
        return this;
    }

    @Step("Натискання кнопки «Login»")
    public void clickLogin() {
        click(loginButton);
    }

    @Step("Авторизація користувача «{username}»")
    public InventoryPage loginAs(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
        return new InventoryPage(driver).waitUntilLoaded();
    }

    @Step("Отримання тексту помилки авторизації")
    public String getErrorMessage() {
        return getText(errorMessage);
    }
}
