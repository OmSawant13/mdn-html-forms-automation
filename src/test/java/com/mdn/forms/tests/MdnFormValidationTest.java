package com.mdn.forms.tests;

import com.mdn.forms.pages.MdnFormValidationPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebElement;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Suite 3: Automates HTML5 & JavaScript Constraint Validation on MDN's live
 * "Client-side form validation" page:
 * - required attribute (valueMissing + native browser validationMessage)
 * - pattern regex attribute ("[Bb]anana|[Cc]herry" -> patternMismatch)
 * - minlength/maxlength & numeric min/max range (rangeUnderflow / rangeOverflow)
 * - Email format validation (typeMismatch) & complete multi-field validation
 * - Custom JS error message via Constraint Validation API (setCustomValidity)
 */
@DisplayName("3. MDN Form Validation Automation Tests")
class MdnFormValidationTest extends BaseTest {

    @Test
    @Tag("critical")
    @DisplayName("TC-09: HTML5 'required' attribute flags empty field (valueMissing) until filled")
    void requiredAttributeValidation() {
        MdnFormValidationPage page = new MdnFormValidationPage(driver);
        page.switchToRequiredExample();

        WebElement input = driver.findElement(MdnFormValidationPage.CHOOSE_FRUIT_INPUT);
        assertNotNull(input.getAttribute("required"), "Input must carry the HTML5 required attribute");
        assertFalse(page.isFieldValid(input), "Empty required input must be invalid");
        assertTrue(page.getValidityFlag(input, "valueMissing"), "validity.valueMissing must be true");
        assertFalse(page.getValidationMessage(input).isEmpty(),
                "Browser must provide a non-empty validationMessage");

        page.clearAndType(MdnFormValidationPage.CHOOSE_FRUIT_INPUT, "banana");
        assertTrue(page.isFieldValid(input), "Filled required input must become valid");

        page.switchToMainPage();
    }

    @Test
    @DisplayName("TC-10: Regex 'pattern' attribute ([Bb]anana|[Cc]herry) rejects 'apple' and accepts 'Cherry'")
    void regexPatternValidation() {
        MdnFormValidationPage page = new MdnFormValidationPage(driver);
        page.switchToRegexPatternExample();

        WebElement input = driver.findElement(MdnFormValidationPage.CHOOSE_FRUIT_INPUT);
        assertEquals("[Bb]anana|[Cc]herry", input.getAttribute("pattern"));

        page.clearAndType(MdnFormValidationPage.CHOOSE_FRUIT_INPUT, "apple");
        assertFalse(page.isFieldValid(input), "'apple' should fail pattern='[Bb]anana|[Cc]herry'");
        assertTrue(page.getValidityFlag(input, "patternMismatch"), "patternMismatch must be true");

        page.clearAndType(MdnFormValidationPage.CHOOSE_FRUIT_INPUT, "Cherry");
        assertTrue(page.isFieldValid(input), "'Cherry' matches pattern and must be valid");
        assertFalse(page.getValidityFlag(input, "patternMismatch"));

        page.switchToMainPage();
    }

    @Test
    @DisplayName("TC-11: Constraining length (minlength=6, maxlength=6) and numeric range (min=1, max=10)")
    void lengthAndNumericRangeValidation() {
        MdnFormValidationPage page = new MdnFormValidationPage(driver);
        page.switchToConstrainingValuesExample();

        WebElement fruitInput = driver.findElement(MdnFormValidationPage.CHOOSE_FRUIT_INPUT);
        WebElement amountInput = driver.findElement(MdnFormValidationPage.AMOUNT_NUMBER_INPUT);

        // Test minlength="6" -> typing "fig" (3 chars) triggers tooShort
        page.clearAndType(MdnFormValidationPage.CHOOSE_FRUIT_INPUT, "fig");
        assertTrue(page.getValidityFlag(fruitInput, "tooShort"),
                "3-character input must trigger validity.tooShort when minlength=6");

        // Test maxlength="6" -> typing "strawberry" gets truncated by browser to 6 chars ("strawb")
        page.clearAndType(MdnFormValidationPage.CHOOSE_FRUIT_INPUT, "strawberry");
        assertEquals(6, fruitInput.getAttribute("value").length(),
                "Browser enforces maxlength=6 by limiting typed text to 6 characters");

        // Test number min="1" max="10"
        page.clearAndType(MdnFormValidationPage.AMOUNT_NUMBER_INPUT, "0");
        assertTrue(page.getValidityFlag(amountInput, "rangeUnderflow"),
                "0 is below min=1 and must trigger rangeUnderflow");

        page.clearAndType(MdnFormValidationPage.AMOUNT_NUMBER_INPUT, "25");
        assertTrue(page.getValidityFlag(amountInput, "rangeOverflow"),
                "25 is above max=10 and must trigger rangeOverflow");

        page.clearAndType(MdnFormValidationPage.AMOUNT_NUMBER_INPUT, "5");
        assertTrue(page.isFieldValid(amountInput), "5 is within [1, 10] and must be valid");

        page.switchToMainPage();
    }

    @Test
    @Tag("critical")
    @DisplayName("TC-12: Full MDN validation form checks required radio, age (12-120), fruit list, and email format")
    void fullValidationFormEndToEnd() {
        MdnFormValidationPage page = new MdnFormValidationPage(driver);
        page.switchToFullValidationExample();

        WebElement radioYes = driver.findElement(MdnFormValidationPage.DRIVER_YES_RADIO);
        WebElement age = driver.findElement(MdnFormValidationPage.AGE_INPUT);
        WebElement fruit = driver.findElement(MdnFormValidationPage.FAVORITE_FRUIT_INPUT);
        WebElement email = driver.findElement(MdnFormValidationPage.FULL_EMAIL_INPUT);

        // Initially required radio and required fruit are missing
        assertFalse(page.isFieldValid(radioYes), "Unselected required radio group must be invalid");
        assertFalse(page.isFieldValid(fruit), "Empty required fruit input must be invalid");

        // Test invalid email format -> typeMismatch
        page.clearAndType(MdnFormValidationPage.FULL_EMAIL_INPUT, "invalid-email-format");
        assertTrue(page.getValidityFlag(email, "typeMismatch"),
                "Email without '@' must trigger validity.typeMismatch");

        // Test age below 12 -> rangeUnderflow
        page.clearAndType(MdnFormValidationPage.AGE_INPUT, "8");
        assertTrue(page.getValidityFlag(age, "rangeUnderflow"),
                "Age 8 is below min=12 and must trigger rangeUnderflow");

        // Now fill valid values across the entire form
        radioYes.click();
        page.clearAndType(MdnFormValidationPage.AGE_INPUT, "21");
        page.clearAndType(MdnFormValidationPage.FAVORITE_FRUIT_INPUT, "Banana");
        page.clearAndType(MdnFormValidationPage.FULL_EMAIL_INPUT, "student@college.edu");
        page.clearAndType(MdnFormValidationPage.SHORT_MESSAGE_TEXTAREA, "All constraints satisfied!");

        assertTrue(page.isFieldValid(radioYes));
        assertTrue(page.isFieldValid(age));
        assertTrue(page.isFieldValid(fruit));
        assertTrue(page.isFieldValid(email));

        page.switchToMainPage();
    }

    @Test
    @DisplayName("TC-13: MDN JavaScript Constraint Validation API sets custom error message on invalid email")
    void customJavaScriptValidationMessage() {
        MdnFormValidationPage page = new MdnFormValidationPage(driver);
        page.switchToCustomErrorExample();

        WebElement email = driver.findElement(MdnFormValidationPage.CUSTOM_EMAIL_INPUT);

        // MDN's JS listener calls: email.setCustomValidity("I am expecting an email address!")
        page.clearAndType(MdnFormValidationPage.CUSTOM_EMAIL_INPUT, "notAnEmail");
        assertTrue(page.getValidityFlag(email, "customError"),
                "MDN's input listener should set validity.customError = true");
        assertEquals("I am expecting an email address!", page.getValidationMessage(email),
                "Custom error message must match MDN's setCustomValidity() text");

        // Entering a valid email clears customValidity("")
        page.clearAndType(MdnFormValidationPage.CUSTOM_EMAIL_INPUT, "valid@mozilla.org");
        assertTrue(page.isFieldValid(email), "Valid email should clear custom error");
        assertEquals("", page.getValidationMessage(email));

        page.switchToMainPage();
    }
}
