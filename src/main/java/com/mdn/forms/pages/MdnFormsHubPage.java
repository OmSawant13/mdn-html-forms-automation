package com.mdn.forms.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/**
 * Page Object for the starting URL given in the case study:
 * https://developer.mozilla.org/en-US/docs/Learn/Forms
 * (which redirects to MDN's "Web forms" learning module hub).
 */
public class MdnFormsHubPage extends BasePage {

    public static final String CASE_STUDY_URL = "https://developer.mozilla.org/en-US/docs/Learn/Forms";

    private final By mainHeading = By.cssSelector("main h1");
    private final By articleTutorialLinks = By.cssSelector("main a[href*='/Forms/']");

    public MdnFormsHubPage(WebDriver driver) {
        super(driver);
    }

    /** Opens the exact MDN URL provided in Topic #60. */
    public MdnFormsHubPage open() {
        log.info("Opening case-study URL {}", CASE_STUDY_URL);
        driver.get(CASE_STUDY_URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(mainHeading));
        demoPause();
        return this;
    }

    public String getHeadingText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(mainHeading)).getText().trim();
    }

    public String getHtmlLangAttribute() {
        return driver.findElement(By.tagName("html")).getAttribute("lang");
    }

    public List<WebElement> getFormTutorialLinks() {
        return driver.findElements(articleTutorialLinks);
    }

    /**
     * Clicks a tutorial link on the MDN Web Forms hub page (e.g. "Your_first_form",
     * "Form_validation", "How_to_structure_a_web_form") and waits for navigation.
     */
    public void clickTutorialBySlug(String tutorialSlug) {
        log.info("Clicking tutorial link '{}'", tutorialSlug);
        By linkLocator = By.cssSelector("main a[href$='/" + tutorialSlug + "']");
        WebElement link = wait.until(ExpectedConditions.presenceOfElementLocated(linkLocator));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'});", link);
        wait.until(ExpectedConditions.elementToBeClickable(link)).click();
        wait.until(ExpectedConditions.urlContains(tutorialSlug));
        wait.until(ExpectedConditions.visibilityOfElementLocated(mainHeading));
    }
}
