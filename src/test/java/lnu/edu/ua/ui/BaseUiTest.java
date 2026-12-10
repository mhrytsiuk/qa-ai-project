package lnu.edu.ua.ui;

import io.qameta.allure.Allure;
import lnu.edu.ua.config.DriverFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;

public abstract class BaseUiTest {
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    protected WebDriver driver;

    @BeforeEach
    public void setUp() {
        logger.info("Initializing WebDriver session");
        driver = DriverFactory.createDriver();
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Фінальний стан сторінки", "image/png",
                    new ByteArrayInputStream(screenshot), ".png");
            logger.info("Closing WebDriver session");
            driver.quit();
        }
    }
}
