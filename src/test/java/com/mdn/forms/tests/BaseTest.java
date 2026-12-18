package com.mdn.forms.tests;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import com.mdn.forms.utils.ExtentReportExtension;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

/**
 * BaseTest manages the Chrome WebDriver lifecycle for each test class.
 *
 * - Default mode: Headless Chrome (fast & reliable for automated runs).
 * - Live Demo mode (for showing the browser window to your examiner):
 *     mvn test -Dheadless=false
 *
 * ExtentReportExtension adds the HTML report (reports/ExtentReport.html),
 * a screenshot per test (reports/screenshots/) and logging (logs/automation.log).
 */
@ExtendWith(ExtentReportExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BaseTest {

    protected final Logger log = LogManager.getLogger(getClass());
    protected WebDriver driver;

    public WebDriver getDriver() {
        return driver;
    }

    @BeforeAll
    void setUpBrowser() {
        ChromeOptions options = new ChromeOptions();
        if (!"false".equalsIgnoreCase(System.getProperty("headless"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1440,900");
        options.addArguments("--disable-notifications");

        log.info("Launching Chrome (headless={})", !"false".equalsIgnoreCase(System.getProperty("headless")));
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(45));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(20));
    }

    @AfterAll
    void tearDownBrowser() {
        if (driver != null) {
            log.info("Closing Chrome");
            driver.quit();
        }
    }
}
