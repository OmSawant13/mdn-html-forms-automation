package com.mdn.forms.tests;

import com.mdn.forms.pages.MdnFormExamplesPage;
import com.mdn.forms.pages.MdnFormsHubPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.WebElement;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Suite 1: Verifies the exact URL given in Case Study #60
 * (https://developer.mozilla.org/en-US/docs/Learn/Forms)
 * and navigates from the MDN Web Forms hub into a live HTML form example.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("1. MDN Web Forms Hub & Navigation Tests")
class MdnHubNavigationTest extends BaseTest {

    @Test
    @Order(1)
    @Tag("critical")
    @DisplayName("TC-01: Case-study URL loads MDN 'Web forms' guide with valid title & heading")
    void caseStudyUrlLoadsWebFormsGuide() {
        MdnFormsHubPage hubPage = new MdnFormsHubPage(driver).open();

        assertTrue(driver.getTitle().toLowerCase().contains("web forms"),
                "Page title should contain 'Web forms', actual: " + driver.getTitle());
        assertEquals("Web forms", hubPage.getHeadingText(),
                "Main <h1> heading on MDN Forms page should be 'Web forms'");
    }

    @Test
    @Order(2)
    @DisplayName("TC-02: Hub page lists core HTML Form tutorials (Your first form, Form validation, etc.)")
    void hubPageListsFormTutorials() {
        MdnFormsHubPage hubPage = new MdnFormsHubPage(driver).open();
        List<WebElement> links = hubPage.getFormTutorialLinks();

        assertTrue(links.size() >= 8,
                "Expected at least 8 form tutorial links on MDN Web Forms hub, found: " + links.size());

        boolean hasFirstForm = links.stream()
                .anyMatch(a -> a.getAttribute("href").contains("Your_first_form"));
        boolean hasValidation = links.stream()
                .anyMatch(a -> a.getAttribute("href").contains("Form_validation"));
        boolean hasStructure = links.stream()
                .anyMatch(a -> a.getAttribute("href").contains("How_to_structure_a_web_form"));

        assertTrue(hasFirstForm, "Hub should link to 'Your first form'");
        assertTrue(hasValidation, "Hub should link to 'Client-side form validation'");
        assertTrue(hasStructure, "Hub should link to 'How to structure a web form'");
    }

    @Test
    @Order(3)
    @DisplayName("TC-03: Navigating from Hub -> 'Your first form' renders the live interactive HTML form")
    void navigateFromHubToFirstFormLiveExample() {
        MdnFormsHubPage hubPage = new MdnFormsHubPage(driver).open();
        hubPage.clickTutorialBySlug("Your_first_form");

        assertTrue(driver.getCurrentUrl().contains("Your_first_form"),
                "Browser should navigate to Your_first_form tutorial");

        MdnFormExamplesPage examplesPage = new MdnFormExamplesPage(driver);
        WebElement runnerFrame = examplesPage.findHydratedLiveSampleIframe(
                MdnFormExamplesPage.FIRST_FORM_FRAME);
        driver.switchTo().frame(runnerFrame);

        assertTrue(driver.findElement(MdnFormExamplesPage.NAME_INPUT).isDisplayed());
        assertTrue(driver.findElement(MdnFormExamplesPage.EMAIL_INPUT).isDisplayed());
        assertTrue(driver.findElement(MdnFormExamplesPage.MESSAGE_TEXTAREA).isDisplayed());
        assertTrue(driver.findElement(MdnFormExamplesPage.SUBMIT_BUTTON).isDisplayed());

        examplesPage.switchToMainPage();
    }
}
