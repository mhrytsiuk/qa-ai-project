package lnu.edu.ua.config;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;

public final class DriverFactory {

    private DriverFactory() {
    }

    public static WebDriver createDriver() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--incognito");
        options.addArguments("--window-size=1920,1080");

        File dockerChromium = new File("/usr/bin/chromium");
        File dockerDriver = new File("/usr/bin/chromedriver");
        boolean isHeadless = Boolean.parseBoolean(System.getProperty("headless", "false"))
                || "true".equalsIgnoreCase(System.getenv("CI"))
                || dockerChromium.exists();

        if (isHeadless) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
        }

        if (dockerChromium.exists() && dockerDriver.exists()) {
            options.setBinary(dockerChromium.getAbsolutePath());
            System.setProperty("webdriver.chrome.driver", dockerDriver.getAbsolutePath());
        } else {
            WebDriverManager.chromedriver().setup();
        }

        WebDriver driver = new ChromeDriver(options);
        if (!isHeadless) {
            driver.manage().window().maximize();
        }
        return driver;
    }
}
