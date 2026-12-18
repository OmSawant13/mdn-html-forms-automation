package com.mdn.forms.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for MDN's "Client-side form validation" tutorial page:
 * https://developer.mozilla.org/en-US/docs/Learn_web_development/Extensions/Forms/Form_validation
 *
 * Covers MDN's live interactive validation forms:
 * - the-required-attribute      (HTML5 required validation)
 * - validate-regular-expression (pattern="[Bb]anana|[Cc]herry")
 * - constraining-values         (minlength/maxlength + number min="1" max="10")
 * - full-example                (radio required, age 12..120, fruit datalist+pattern, email, maxlength textarea)
 * - custom-error-message        (JavaScript Constraint Validation setCustomValidity)
 */
public class MdnFormValidationPage extends BasePage {

    public static final String VALIDATION_URL =
            "https://developer.mozilla.org/en-US/docs/Learn_web_development/Extensions/Forms/Form_validation";

    public static final String REQUIRED_FRAME = "the-required-attribute";
    public static final String REGEX_PATTERN_FRAME = "validate-regular-expression";
    public static final String CONSTRAINING_VALUES_FRAME = "constraining-values";
    public static final String FULL_VALIDATION_FRAME = "full-example";
    public static final String CUSTOM_ERROR_FRAME = "custom-error-message";

    // Common locators inside MDN's validation widgets
    public static final By CHOOSE_FRUIT_INPUT = By.id("choose");
    public static final By AMOUNT_NUMBER_INPUT = By.id("number");
    public static final By CUSTOM_EMAIL_INPUT = By.id("mail");
    public static final By SUBMIT_BUTTON = By.cssSelector("form button");

    // Locators inside full-example
    public static final By DRIVER_YES_RADIO = By.id("r1");
    public static final By DRIVER_NO_RADIO = By.id("r2");
    public static final By AGE_INPUT = By.id("n1");
    public static final By FAVORITE_FRUIT_INPUT = By.id("t1");
    public static final By FULL_EMAIL_INPUT = By.id("t2");
    public static final By SHORT_MESSAGE_TEXTAREA = By.id("t3");

    public MdnFormValidationPage(WebDriver driver) {
        super(driver);
    }

    public void switchToRequiredExample() {
        openLiveSampleWidget(VALIDATION_URL, REQUIRED_FRAME, CHOOSE_FRUIT_INPUT);
    }

    public void switchToRegexPatternExample() {
        openLiveSampleWidget(VALIDATION_URL, REGEX_PATTERN_FRAME, CHOOSE_FRUIT_INPUT);
    }

    public void switchToConstrainingValuesExample() {
        openLiveSampleWidget(VALIDATION_URL, CONSTRAINING_VALUES_FRAME, AMOUNT_NUMBER_INPUT);
    }

    public void switchToFullValidationExample() {
        openLiveSampleWidget(VALIDATION_URL, FULL_VALIDATION_FRAME, FAVORITE_FRUIT_INPUT);
    }

    public void switchToCustomErrorExample() {
        openLiveSampleWidget(VALIDATION_URL, CUSTOM_ERROR_FRAME, CUSTOM_EMAIL_INPUT);
    }
}
