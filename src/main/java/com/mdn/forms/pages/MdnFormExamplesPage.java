package com.mdn.forms.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page Objects & Locators for MDN's live interactive HTML form examples:
 * 1. "Your first form" (Contact form: Name, Email, Message textarea, Submit button)
 * 2. "Basic native form controls" (Checkboxes and Radio button groups)
 * 3. "Other form controls" (<select> dropdown and <optgroup> grouped dropdown)
 * 4. "How to structure a web form" (<fieldset>, <legend>, explicit <label for>, Payment Form)
 */
public class MdnFormExamplesPage extends BasePage {

    public static final String YOUR_FIRST_FORM_URL =
            "https://developer.mozilla.org/en-US/docs/Learn_web_development/Extensions/Forms/Your_first_form";
    public static final String BASIC_CONTROLS_URL =
            "https://developer.mozilla.org/en-US/docs/Learn_web_development/Extensions/Forms/Basic_native_form_controls";
    public static final String OTHER_CONTROLS_URL =
            "https://developer.mozilla.org/en-US/docs/Learn_web_development/Extensions/Forms/Other_form_controls";
    public static final String STRUCTURE_FORM_URL =
            "https://developer.mozilla.org/en-US/docs/Learn_web_development/Extensions/Forms/How_to_structure_a_web_form";

    // Live widget IDs on MDN pages
    public static final String FIRST_FORM_FRAME = "summary";
    public static final String CHECKBOX_FRAME = "checkbox";
    public static final String RADIO_FRAME = "radio";
    public static final String SELECT_SIMPLE_FRAME = "basic_example";
    public static final String SELECT_OPTGROUP_FRAME = "using_optgroup";
    public static final String FIELDSET_LEGEND_FRAME = "fieldset-legend";
    public static final String PAYMENT_STRUCTURE_FRAME = "building_a_form_structure";

    // Locators inside "Your first form" (summary)
    public static final By NAME_INPUT = By.id("name");
    public static final By EMAIL_INPUT = By.id("mail");
    public static final By MESSAGE_TEXTAREA = By.id("msg");
    public static final By SUBMIT_BUTTON = By.cssSelector("button[type='submit']");

    public MdnFormExamplesPage(WebDriver driver) {
        super(driver);
    }

    public void openYourFirstFormExample() {
        openLiveSampleWidget(YOUR_FIRST_FORM_URL, FIRST_FORM_FRAME, NAME_INPUT);
    }

    public void openCheckboxExample() {
        openLiveSampleWidget(BASIC_CONTROLS_URL, CHECKBOX_FRAME, By.id("carrots"));
    }

    public void openRadioExample() {
        openLiveSampleWidget(BASIC_CONTROLS_URL, RADIO_FRAME, By.id("soup"));
    }

    public void openSelectDropdownExample() {
        openLiveSampleWidget(OTHER_CONTROLS_URL, SELECT_SIMPLE_FRAME, By.id("simple"));
    }

    public void openOptgroupDropdownExample() {
        openLiveSampleWidget(OTHER_CONTROLS_URL, SELECT_OPTGROUP_FRAME, By.id("groups"));
    }

    public void openFieldsetLegendExample() {
        openLiveSampleWidget(STRUCTURE_FORM_URL, FIELDSET_LEGEND_FRAME, By.tagName("fieldset"));
    }

    public void openPaymentFormStructureExample() {
        openLiveSampleWidget(STRUCTURE_FORM_URL, PAYMENT_STRUCTURE_FRAME, By.id("card"));
    }

    public List<WebElement> getAllFormControlsInCurrentFrame() {
        return driver.findElements(
                By.cssSelector("input:not([type='hidden']):not([type='submit']):not([type='button']), select, textarea"));
    }
}
