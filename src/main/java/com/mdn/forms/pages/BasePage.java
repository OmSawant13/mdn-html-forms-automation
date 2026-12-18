package com.mdn.forms.pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * BasePage provides shared Selenium helpers used by all MDN Form pages:
 * - Explicit waits (WebDriverWait)
 * - Extracting & opening MDN's live widget runners (<mdn-live-sample-result> -> <mdn-play-runner> -> <iframe>)
 * - Reading HTML5 Constraint Validation API properties (checkValidity(), validity flags, validationMessage)
 */
public class BasePage {

    /** Caches verified live MDN widget runner URLs (mdnplay.dev) per tutorial page + liveId. */
    private static final Map<String, String> VERIFIED_WIDGET_URLS = new HashMap<>();

    protected final Logger log = LogManager.getLogger(getClass());
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    /**
     * Locates the hydrated live-runner <iframe> inside MDN's Shadow DOM widget:
     *   <mdn-live-sample-result> -> #shadow-root -> <mdn-play-runner> -> #shadow-root -> <iframe>
     */
    public WebElement findHydratedLiveSampleIframe(String frameOrLiveId) {
        driver.switchTo().defaultContent();
        String liveId = normalizeLiveId(frameOrLiveId);

        return wait.until(d -> {
            Object result = ((JavascriptExecutor) d).executeScript(
                    "const id = arguments[0];" +
                    "const preFrame = document.querySelector(`iframe[data-live-id='${id}']`);" +
                    "if (preFrame) { preFrame.scrollIntoView({block: 'center'}); }" +
                    "for (const sample of document.querySelectorAll('mdn-live-sample-result')) {" +
                    "  if (sample.liveId === id || sample.getAttribute('live-id') === id) {" +
                    "    sample.scrollIntoView({block: 'center'});" +
                    "    const runner = sample.shadowRoot && sample.shadowRoot.querySelector('mdn-play-runner');" +
                    "    const iframe = runner && runner.shadowRoot && runner.shadowRoot.querySelector('iframe');" +
                    "    if (iframe && iframe.src && !iframe.src.startsWith('about:blank') && iframe.src.includes('state=')) {" +
                    "      return iframe;" +
                    "    }" +
                    "  }" +
                    "}" +
                    "return null;",
                    liveId
            );
            return (result instanceof WebElement) ? (WebElement) result : null;
        });
    }

    /**
     * Opens the MDN tutorial page (if not already cached), extracts the live MDN widget's official
     * Mozilla runner URL (https://*.mdnplay.dev/.../runner.html?...) from the Shadow DOM iframe,
     * and opens the live form widget so native WebDriver keyboard & mouse interactions work reliably.
     */
    public void openLiveSampleWidget(String tutorialPageUrl, String frameOrLiveId, By expectedElement) {
        String liveId = normalizeLiveId(frameOrLiveId);
        String cacheKey = tutorialPageUrl + "#" + liveId;
        log.info("Opening live MDN widget '{}' from {}", liveId, tutorialPageUrl);

        String runnerUrl = VERIFIED_WIDGET_URLS.get(cacheKey);
        if (runnerUrl != null) {
            driver.get(runnerUrl);
            wait.until(ExpectedConditions.presenceOfElementLocated(expectedElement));
            demoPause();
            return;
        }

        for (int attempt = 1; attempt <= 2; attempt++) {
            driver.get(tutorialPageUrl);
            WebElement runnerIframe = findHydratedLiveSampleIframe(liveId);
            runnerUrl = runnerIframe.getDomProperty("src");

            driver.get(runnerUrl);
            try {
                new WebDriverWait(driver, Duration.ofSeconds(12))
                        .until(ExpectedConditions.presenceOfElementLocated(expectedElement));
                VERIFIED_WIDGET_URLS.put(cacheKey, runnerUrl);
                demoPause();
                return;
            } catch (TimeoutException e) {
                if (attempt == 2) {
                    throw e;
                }
            }
        }
    }

    private String normalizeLiveId(String frameOrLiveId) {
        return frameOrLiveId.startsWith("frame_")
                ? frameOrLiveId.substring("frame_".length())
                : frameOrLiveId;
    }

    /** Switches WebDriver back to default content if inside a frame. */
    public void switchToMainPage() {
        driver.switchTo().defaultContent();
    }

    /** Optional demo delay (in ms) when running with -DslowMo=800 so you/examiner can watch live. */
    public void demoPause() {
        String raw = System.getProperty("slowMo");
        if (raw == null || raw.isBlank() || raw.startsWith("$")) {
            return;
        }
        try {
            long ms = Long.parseLong(raw.trim());
            if (ms > 0) {
                Thread.sleep(ms);
            }
        } catch (NumberFormatException | InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    /** Clears an input/textarea and types text into it using standard WebDriver commands. */
    public void clearAndType(By locator, String text) {
        log.info("Typing '{}' into {}", text, locator);
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        element.clear();
        element.sendKeys(text);
        demoPause();
    }

    /** Checks element.checkValidity() via the browser's HTML5 Constraint Validation API. */
    public boolean isFieldValid(WebElement field) {
        Boolean valid = (Boolean) ((JavascriptExecutor) driver)
                .executeScript("return arguments[0].checkValidity();", field);
        return Boolean.TRUE.equals(valid);
    }

    /** Reads a specific HTML5 ValidityState flag (e.g., valueMissing, patternMismatch, typeMismatch). */
    public boolean getValidityFlag(WebElement field, String flagName) {
        Boolean flag = (Boolean) ((JavascriptExecutor) driver)
                .executeScript("return arguments[0].validity[arguments[1]];", field, flagName);
        return Boolean.TRUE.equals(flag);
    }

    /** Returns the browser's native or custom validation error message for a form control. */
    public String getValidationMessage(WebElement field) {
        Object msg = ((JavascriptExecutor) driver)
                .executeScript("return arguments[0].validationMessage;", field);
        return msg == null ? "" : msg.toString();
    }
}
