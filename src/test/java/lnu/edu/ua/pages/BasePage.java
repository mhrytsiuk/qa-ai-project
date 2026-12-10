package lnu.edu.ua.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public abstract class BasePage {
    private static final int TIMEOUT_SECONDS = 10;

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT_SECONDS));
        this.wait.ignoring(StaleElementReferenceException.class);
    }

    public void openUrl(String url) {
        driver.get(url);
    }

    public void waitForUrlContains(String urlPart) {
        wait.until(ExpectedConditions.urlContains(urlPart));
    }

    public WebElement find(By locator) {
        return wait.until(ExpectedConditions.refreshed(
                ExpectedConditions.visibilityOfElementLocated(locator)
        ));
    }

    public void click(By locator) {
        wait.until(webDriver -> {
            WebElement element = ExpectedConditions.elementToBeClickable(locator).apply(webDriver);
            if (element == null) {
                return false;
            }
            element.click();
            return true;
        });
    }

    public void type(By locator, String text) {
        wait.until(webDriver -> {
            WebElement element = webDriver.findElement(locator);
            if (!element.isDisplayed()) {
                return false;
            }
            element.clear();
            element.sendKeys(text);
            return true;
        });
    }

    public String getText(By locator) {
        return wait.until(webDriver -> {
            WebElement element = webDriver.findElement(locator);
            return element.isDisplayed() ? element.getText() : null;
        });
    }

    public List<String> getTexts(By locator) {
        return wait.until(webDriver -> {
            List<WebElement> elements = webDriver.findElements(locator);
            if (elements.isEmpty()) {
                return null;
            }
            for (WebElement element : elements) {
                if (!element.isDisplayed()) {
                    return null;
                }
            }
            return elements.stream()
                    .map(WebElement::getText)
                    .toList();
        });
    }

    public void selectByValue(By locator, String value) {
        wait.until(webDriver -> {
            WebElement element = webDriver.findElement(locator);
            if (!element.isDisplayed()) {
                return false;
            }
            new Select(element).selectByValue(value);
            return true;
        });
    }
}
