package com.mdn.forms.tests;

import com.mdn.forms.pages.MdnFormExamplesPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Suite 2: Automates real MDN HTML Form Inputs across MDN's live interactive examples:
 * - Text input, Email input, Multi-line Textarea & Submit button ("Your first form")
 * - Checkboxes with default checked state & multi-select ("Basic native form controls")
 * - Radio button groups with mutual exclusion ("Basic native form controls")
 * - <select> single dropdown & <optgroup> categorized dropdown ("Other form controls")
 * - Complex structured Payment Form inputs ("How to structure a web form")
 */
@DisplayName("2. MDN Form Inputs Automation Tests")
class MdnFormInputsTest extends BaseTest {

    @Test
    @Tag("critical")
    @DisplayName("TC-04: Fill Name, Email, Message textarea and submit on MDN 'Your first form'")
    void fillAndSubmitYourFirstForm() {
        MdnFormExamplesPage page = new MdnFormExamplesPage(driver);
        page.openYourFirstFormExample();

        page.clearAndType(MdnFormExamplesPage.NAME_INPUT, "Om Sawant");
        page.clearAndType(MdnFormExamplesPage.EMAIL_INPUT, "om.sawant@example.com");
        page.clearAndType(MdnFormExamplesPage.MESSAGE_TEXTAREA,
                "Automated test message on MDN live HTML form.");

        assertEquals("Om Sawant",
                driver.findElement(MdnFormExamplesPage.NAME_INPUT).getAttribute("value"));
        assertEquals("om.sawant@example.com",
                driver.findElement(MdnFormExamplesPage.EMAIL_INPUT).getAttribute("value"));
        assertEquals("Automated test message on MDN live HTML form.",
                driver.findElement(MdnFormExamplesPage.MESSAGE_TEXTAREA).getAttribute("value"));

        WebElement submitBtn = driver.findElement(MdnFormExamplesPage.SUBMIT_BUTTON);
        assertEquals("Send your message", submitBtn.getText().trim());
        submitBtn.click(); // MDN's live form intercepts submit with event.preventDefault()

        page.switchToMainPage();
    }

    @Test
    @DisplayName("TC-05: Checkboxes support default checked state and independent toggling on MDN")
    void checkboxGroupInteraction() {
        MdnFormExamplesPage page = new MdnFormExamplesPage(driver);
        page.openCheckboxExample();

        WebElement carrots = driver.findElement(By.id("carrots"));
        WebElement peas = driver.findElement(By.id("peas"));
        WebElement cabbage = driver.findElement(By.id("cabbage"));

        // On MDN's live example, 'Carrots' is checked by default; Peas & Cabbage are unchecked
        assertTrue(carrots.isSelected(), "'Carrots' checkbox should be checked by default on MDN");
        assertFalse(peas.isSelected(), "'Peas' checkbox should start unchecked");
        assertFalse(cabbage.isSelected(), "'Cabbage' checkbox should start unchecked");

        // Select Peas & Cabbage, uncheck Carrots
        peas.click();
        cabbage.click();
        carrots.click();

        assertFalse(carrots.isSelected());
        assertTrue(peas.isSelected());
        assertTrue(cabbage.isSelected());

        page.switchToMainPage();
    }

    @Test
    @DisplayName("TC-06: Radio button group enforces mutual exclusion (Soup / Curry / Pizza) on MDN")
    void radioButtonMutualExclusion() {
        MdnFormExamplesPage page = new MdnFormExamplesPage(driver);
        page.openRadioExample();

        WebElement soup = driver.findElement(By.id("soup"));
        WebElement curry = driver.findElement(By.id("curry"));
        WebElement pizza = driver.findElement(By.id("pizza"));

        // MDN sets 'Soup' as checked initially
        assertTrue(soup.isSelected(), "'Soup' radio should be selected initially");

        curry.click();
        assertTrue(curry.isSelected(), "'Curry' should now be selected");
        assertFalse(soup.isSelected(), "'Soup' should be deselected automatically");

        pizza.click();
        assertTrue(pizza.isSelected(), "'Pizza' should now be selected");
        assertFalse(curry.isSelected(), "'Curry' should be deselected automatically");

        page.switchToMainPage();
    }

    @Test
    @DisplayName("TC-07: <select> dropdown and <optgroup> categorized dropdown selection on MDN")
    void selectAndOptgroupDropdowns() {
        MdnFormExamplesPage page = new MdnFormExamplesPage(driver);
        page.openSelectDropdownExample();

        Select simpleSelect = new Select(driver.findElement(By.id("simple")));
        assertEquals("Cherry", simpleSelect.getFirstSelectedOption().getText().trim(),
                "MDN marks 'Cherry' as <option selected>");
        assertEquals(3, simpleSelect.getOptions().size());

        simpleSelect.selectByVisibleText("Lemon");
        assertEquals("Lemon", simpleSelect.getFirstSelectedOption().getText().trim());

        // Now test MDN's <optgroup> example (fruits & vegetables)
        page.openOptgroupDropdownExample();
        WebElement groupsElement = driver.findElement(By.id("groups"));
        List<WebElement> optgroups = groupsElement.findElements(By.tagName("optgroup"));
        assertEquals(2, optgroups.size(), "Expected 2 <optgroup> categories (fruits, vegetables)");

        Select groupedSelect = new Select(groupsElement);
        groupedSelect.selectByVisibleText("Eggplant");
        assertEquals("Eggplant", groupedSelect.getFirstSelectedOption().getText().trim());

        page.switchToMainPage();
    }

    @Test
    @Tag("critical")
    @DisplayName("TC-08: Complete MDN structured Payment Form (radio title, password, card dropdown, MM/YY expiry)")
    void fillStructuredPaymentForm() {
        MdnFormExamplesPage page = new MdnFormExamplesPage(driver);
        page.openPaymentFormStructureExample();

        driver.findElement(By.id("title_2")).click(); // King
        page.clearAndType(By.id("name"), "Om Sawant");
        page.clearAndType(By.id("mail"), "om@university.edu");
        page.clearAndType(By.id("pwd"), "ExamProject#2026");

        Select cardType = new Select(driver.findElement(By.id("card")));
        cardType.selectByValue("mc"); // Mastercard

        page.clearAndType(By.id("number"), "4111222233334444");
        page.clearAndType(By.id("expiration"), "08/29");

        assertTrue(driver.findElement(By.id("title_2")).isSelected());
        assertEquals("mc", cardType.getFirstSelectedOption().getAttribute("value"));
        assertTrue(page.isFieldValid(driver.findElement(By.id("expiration"))),
                "08/29 matches MDN's MM/YY expiration regex pattern");

        page.switchToMainPage();
    }
}
