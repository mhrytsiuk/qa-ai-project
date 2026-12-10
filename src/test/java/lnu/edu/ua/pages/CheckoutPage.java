package lnu.edu.ua.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutPage extends BasePage {
    private final By firstNameInput = By.id("first-name");
    private final By lastNameInput = By.id("last-name");
    private final By postalCodeInput = By.id("postal-code");
    private final By continueButton = By.id("continue");
    private final By finishButton = By.id("finish");
    private final By completeHeader = By.cssSelector("[data-test='complete-header']");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public CheckoutPage waitStepOneLoaded() {
        waitForUrlContains("checkout-step-one.html");
        find(firstNameInput);
        return this;
    }

    @Step("Заповнення даних доставки: {firstName} {lastName}, індекс {postalCode}")
    public CheckoutPage fillShippingInfo(String firstName, String lastName, String postalCode) {
        type(firstNameInput, firstName);
        type(lastNameInput, lastName);
        type(postalCodeInput, postalCode);
        return this;
    }

    @Step("Перехід до етапу підтвердження замовлення")
    public CheckoutPage clickContinue() {
        click(continueButton);
        waitForUrlContains("checkout-step-two.html");
        find(finishButton);
        return this;
    }

    @Step("Підтвердження замовлення кнопкою «Finish»")
    public CheckoutPage clickFinish() {
        click(finishButton);
        waitForUrlContains("checkout-complete.html");
        return this;
    }

    @Step("Отримання повідомлення про успішне оформлення замовлення")
    public String getCompleteHeader() {
        return getText(completeHeader);
    }
}
