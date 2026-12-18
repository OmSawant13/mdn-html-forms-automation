package com.mdn.forms.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.mdn.forms.tests.BaseTest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.WebDriver;

import java.util.Optional;

/**
 * JUnit 5 extension that writes every test result into an Extent HTML report
 * (reports/ExtentReport.html), attaches a screenshot for every test (pass or fail),
 * and logs each step to the console and logs/automation.log.
 */
public class ExtentReportExtension implements BeforeEachCallback, TestWatcher, AfterAllCallback {

    private static final Logger log = LogManager.getLogger(ExtentReportExtension.class);
    private static final ExtentReports EXTENT = createReport();
    private static final ThreadLocal<ExtentTest> CURRENT = new ThreadLocal<>();

    private static ExtentReports createReport() {
        ExtentSparkReporter spark = new ExtentSparkReporter("reports/ExtentReport.html");
        spark.config().setDocumentTitle("MDN HTML Forms - Automation Report");
        spark.config().setReportName("Topic 60: MDN HTML Forms (Selenium + JUnit 5)");
        spark.config().setTheme(Theme.STANDARD);

        ExtentReports extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Application", "https://developer.mozilla.org/en-US/docs/Learn/Forms");
        extent.setSystemInfo("Browser", "Google Chrome");
        extent.setSystemInfo("Headless", String.valueOf(!"false".equalsIgnoreCase(System.getProperty("headless"))));
        extent.setSystemInfo("OS", System.getProperty("os.name"));
        extent.setSystemInfo("Java", System.getProperty("java.version"));
        return extent;
    }

    @Override
    public void beforeEach(ExtensionContext context) {
        String suite = context.getParent().map(ExtensionContext::getDisplayName).orElse("Suite");
        ExtentTest test = EXTENT.createTest(context.getDisplayName())
                .assignCategory(suite);
        context.getTags().forEach(test::assignCategory);
        CURRENT.set(test);
        log.info("===== START {} =====", context.getDisplayName());
        test.info("Test started");
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        log.info("PASS  {}", context.getDisplayName());
        finish(context, Status.PASS, "Test passed");
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        log.error("FAIL  {} -> {}", context.getDisplayName(), cause.toString());
        CURRENT.get().fail(cause);
        finish(context, Status.FAIL, "Test failed: " + cause.getMessage());
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        log.warn("SKIP  {} -> {}", context.getDisplayName(), cause.getMessage());
        finish(context, Status.SKIP, "Test aborted: " + cause.getMessage());
    }

    private void finish(ExtensionContext context, Status status, String message) {
        ExtentTest test = CURRENT.get();
        if (test == null) {
            return;
        }
        WebDriver driver = driverOf(context);
        String shotName = context.getDisplayName().split(":")[0] + "_" + status;
        String shot = ScreenshotUtil.capture(driver, shotName);
        if (shot != null) {
            test.log(status, message, MediaEntityBuilder.createScreenCaptureFromPath(shot).build());
        } else {
            test.log(status, message);
        }
        CURRENT.remove();
    }

    private WebDriver driverOf(ExtensionContext context) {
        Optional<Object> instance = context.getTestInstance();
        return instance.filter(BaseTest.class::isInstance)
                .map(o -> ((BaseTest) o).getDriver())
                .orElse(null);
    }

    @Override
    public void afterAll(ExtensionContext context) {
        // Flushing after every class keeps the report up to date even if a later class crashes.
        EXTENT.flush();
        log.info("Extent report updated: reports/ExtentReport.html");
    }
}
