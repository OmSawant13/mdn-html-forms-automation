package com.mdn.forms.tests;

import com.mdn.forms.pages.MdnFormExamplesPage;
import com.mdn.forms.pages.MdnFormsHubPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Suite 4: Automates Labels & Web Accessibility (a11y) checks on MDN's live forms:
 * - Explicit <label for="id"> programmatic association for every form control
 * - Clicking a <label> transfers focus to text inputs and toggles radio/checkbox controls
 * - Semantic grouping: every <fieldset> has a non-empty <legend>
 * - Page-level accessibility landmarks (<html lang="en-US">, <main>, accessible button text)
 * - Keyboard-only accessibility: sequential Tab focus order across form controls
 */
@DisplayName("4. MDN Labels & Accessibility (a11y) Checks")
class MdnLabelsAndAccessibilityTest extends BaseTest {

    @Test
    @Tag("critical")
    @DisplayName("TC-14: Every input/textarea in MDN 'Your first form' has a matching non-empty <label for='id'>")
    void allControlsHaveExplicitForLabels() {
        MdnFormExamplesPage page = new MdnFormExamplesPage(driver);
        page.openYourFirstFormExample();

        List<WebElement> controls = page.getAllFormControlsInCurrentFrame();
        assertEquals(3, controls.size(), "Expected Name, Email, and Message controls");

        for (WebElement control : controls) {
            String id = control.getAttribute("id");
            assertNotNull(id, "Form control must have an id attribute");
            assertFalse(id.isBlank(), "Form control id must not be blank");

            List<WebElement> matchingLabels = driver.findElements(
                    By.cssSelector("label[for='" + id + "']"));
            assertEquals(1, matchingLabels.size(),
                    "Control #" + id + " must have exactly one <label for='" + id + "'>");
            assertFalse(matchingLabels.get(0).getText().trim().isEmpty(),
                    "Label for #" + id + " must have visible descriptive text");
        }

        page.switchToMainPage();
    }

    @Test
    @DisplayName("TC-15: Clicking <label> elements focuses text inputs and selects radio buttons (hit-area a11y)")
    void clickingLabelFocusesOrActivatesAssociatedControl() {
        MdnFormExamplesPage page = new MdnFormExamplesPage(driver);

        // 1. Clicking "Email:" label focuses #mail input in "Your first form"
        page.openYourFirstFormExample();
        driver.findElement(By.cssSelector("label[for='mail']")).click();
        WebElement activeInFirstForm = driver.switchTo().activeElement();
        assertEquals("mail", activeInFirstForm.getAttribute("id"),
                "Clicking <label for='mail'> must move focus to #mail input");

        // 2. Clicking "Medium" label selects #size_2 radio button in "How to structure a web form"
        page.openFieldsetLegendExample();
        WebElement mediumRadio = driver.findElement(By.id("size_2"));
        assertFalse(mediumRadio.isSelected());

        driver.findElement(By.cssSelector("label[for='size_2']")).click();
        assertTrue(mediumRadio.isSelected(),
                "Clicking <label for='size_2'> must select the 'Medium' radio button");

        page.switchToMainPage();
    }

    @Test
    @DisplayName("TC-16: Semantic <fieldset> groups in MDN forms always contain a descriptive <legend>")
    void fieldsetsContainDescriptiveLegend() {
        MdnFormExamplesPage page = new MdnFormExamplesPage(driver);
        page.openFieldsetLegendExample();

        WebElement fieldset = driver.findElement(By.tagName("fieldset"));
        List<WebElement> legends = fieldset.findElements(By.tagName("legend"));
        assertEquals(1, legends.size(), "Each <fieldset> must contain a <legend>");
        assertEquals("Fruit juice size", legends.get(0).getText().trim());

        // Also check MDN's full Payment Form structure example
        page.openPaymentFormStructureExample();
        List<WebElement> paymentFieldsets = driver.findElements(By.tagName("fieldset"));
        assertFalse(paymentFieldsets.isEmpty(), "Payment form should use <fieldset> for radio group");
        for (WebElement fs : paymentFieldsets) {
            WebElement legend = fs.findElement(By.tagName("legend"));
            assertFalse(legend.getText().trim().isEmpty(), "<legend> text must not be empty");
        }

        page.switchToMainPage();
    }

    @Test
    @DisplayName("TC-17: MDN Web Forms page declares valid document language, <main> landmark, and iframe titles")
    void documentLanguageLandmarksAndIframeTitles() {
        MdnFormsHubPage hubPage = new MdnFormsHubPage(driver).open();

        // WCAG 3.1.1 Language of Page
        String lang = hubPage.getHtmlLangAttribute();
        assertNotNull(lang, "<html> element must declare a lang attribute");
        assertTrue(lang.toLowerCase().startsWith("en"),
                "Expected English lang attribute on MDN en-US page, got: " + lang);

        // WCAG 1.3.1 Landmark regions (<main> and <nav>)
        assertTrue(driver.findElement(By.tagName("main")).isDisplayed(),
                "Page must expose a visible <main> landmark");
        assertFalse(driver.findElements(By.tagName("nav")).isEmpty(),
                "Page must expose <nav> navigation landmarks");

        // WCAG 4.1.2 Every hydrated live sample runner <iframe> on MDN exposes title & aria-live
        driver.get(MdnFormExamplesPage.YOUR_FIRST_FORM_URL);
        MdnFormExamplesPage examplesPage = new MdnFormExamplesPage(driver);
        WebElement sampleIframe = examplesPage.findHydratedLiveSampleIframe(MdnFormExamplesPage.FIRST_FORM_FRAME);
        String iframeTitle = sampleIframe.getAttribute("title");
        assertNotNull(iframeTitle);
        assertFalse(iframeTitle.isBlank(), "Embedded form sample <iframe> must have an accessible title");
        assertEquals("polite", sampleIframe.getAttribute("aria-live"),
                "MDN live runner iframe should expose aria-live='polite'");
    }

    @Test
    @DisplayName("TC-18: Keyboard accessibility — Tab key moves focus sequentially (Name -> Email -> Message -> Button)")
    void keyboardTabOrderAcrossFormControls() {
        MdnFormExamplesPage page = new MdnFormExamplesPage(driver);
        page.openYourFirstFormExample();

        WebElement nameInput = driver.findElement(MdnFormExamplesPage.NAME_INPUT);
        nameInput.click();
        assertEquals("name", driver.switchTo().activeElement().getAttribute("id"));

        // Tab 1 -> Email (#mail)
        driver.switchTo().activeElement().sendKeys(Keys.TAB);
        assertEquals("mail", driver.switchTo().activeElement().getAttribute("id"),
                "First Tab from Name must focus Email (#mail)");

        // Tab 2 -> Message textarea (#msg)
        driver.switchTo().activeElement().sendKeys(Keys.TAB);
        assertEquals("msg", driver.switchTo().activeElement().getAttribute("id"),
                "Second Tab must focus Message textarea (#msg)");

        // Tab 3 -> Submit button ("Send your message")
        driver.switchTo().activeElement().sendKeys(Keys.TAB);
        WebElement focusedButton = driver.switchTo().activeElement();
        assertEquals("button", focusedButton.getTagName().toLowerCase(),
                "Third Tab must focus the Submit <button>");
        assertEquals("Send your message", focusedButton.getText().trim());

        page.switchToMainPage();
    }
}
