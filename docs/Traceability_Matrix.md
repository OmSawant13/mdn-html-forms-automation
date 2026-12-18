# Requirements Traceability Matrix (RTM): Topic 60, MDN HTML Forms Examples

**Application:** https://developer.mozilla.org/en-US/docs/Learn/Forms
**Scope (from the case study):** form inputs, validation, labels and accessibility checks
**Date:** 11 Dec 2026 · **Prepared by:** Om Sawant

Each requirement maps to the test cases that cover it, the tool and file that automate it, the latest result, and any defect raised against it.

**Legend:** ★ = one of the 6 critical Selenium scenarios (`@Tag("critical")`, run with `mvn test -Dgroups=critical`).

| Req ID | Requirement | Test case(s) | Tool | Automated in | Result | Defect |
|---|---|---|---|---|---|---|
| R-01 | Case-study URL opens the MDN "Web forms" guide | TC-01 ★ | Selenium | MdnHubNavigationTest | Pass | DEF-06 |
| R-02 | Hub page lists the core form tutorials | TC-02 | Selenium | MdnHubNavigationTest | Pass | |
| R-03 | User can navigate from the hub to a live form example | TC-03 | Selenium | MdnHubNavigationTest | Pass | |
| R-04 | Text input, email input and textarea accept and keep typed values | TC-04 ★, CY-01 | Selenium, Cypress | MdnFormInputsTest, mdn_first_form.cy.js | Pass | DEF-01 |
| R-05 | Form submit button is present and clickable | TC-04 ★, CY-01 | Selenium, Cypress | MdnFormInputsTest, mdn_first_form.cy.js | Pass | DEF-05 |
| R-06 | Checkboxes keep their default state and toggle independently | TC-05 | Selenium | MdnFormInputsTest | Pass | |
| R-07 | Radio buttons in a group are mutually exclusive | TC-06 | Selenium | MdnFormInputsTest | Pass | DEF-04 |
| R-08 | `<select>` and `<optgroup>` dropdowns show defaults and allow selection | TC-07 | Selenium | MdnFormInputsTest | Pass | |
| R-09 | Structured payment form can be filled completely | TC-08 ★ | Selenium | MdnFormInputsTest | Pass | DEF-02, DEF-03, DEF-04 |
| R-10 | `required` fields block an empty value (`valueMissing`) | TC-09 ★ | Selenium | MdnFormValidationTest | Pass | DEF-01 |
| R-11 | `pattern` attribute rejects values that don't match the regex | TC-10 | Selenium | MdnFormValidationTest | Pass | |
| R-12 | `minlength`/`maxlength` and numeric `min`/`max` are enforced | TC-11 | Selenium | MdnFormValidationTest | Pass | |
| R-13 | Email format is checked (`typeMismatch`) and a full form validates end to end | TC-12 ★, CY-01 | Selenium, Cypress | MdnFormValidationTest, mdn_first_form.cy.js | Pass | |
| R-14 | Custom JavaScript error message via `setCustomValidity()` | TC-13 | Selenium | MdnFormValidationTest | Pass | |
| R-15 | Every control has a matching `<label for="id">` | TC-14 ★, CY-01 | Selenium, Cypress | MdnLabelsAndAccessibilityTest, mdn_first_form.cy.js | Pass | |
| R-16 | Clicking a label focuses or selects its control | TC-15 | Selenium | MdnLabelsAndAccessibilityTest | Pass | |
| R-17 | Every `<fieldset>` has a descriptive `<legend>` | TC-16 | Selenium | MdnLabelsAndAccessibilityTest | Pass | |
| R-18 | Page declares `lang`, `<main>`/`<nav>` landmarks and ARIA on widgets | TC-17 | Selenium | MdnLabelsAndAccessibilityTest | Pass | |
| R-19 | Keyboard Tab order is logical (Name → Email → Message → Button) | TC-18 | Selenium | MdnLabelsAndAccessibilityTest | Pass | |
| R-20 | Hub page stays fast under normal load (10 users, < 3 s, 0 errors) | LT-01 | JMeter | jmeter/LT01_Forms_Hub_Load.jmx | Pass (avg 270 ms, 0% errors) | DEF-06 |
| R-21 | A learner's tutorial journey stays fast (4 pages, < 4 s each) | LT-02 | JMeter | jmeter/LT02_Form_Tutorials_Journey.jmx | Pass (avg 238 ms, 0% errors) | |
| R-22 | Search API and page JSON handle a spike (20 users in 5 s, < 2–3 s) | LT-03 | JMeter | jmeter/LT03_Spike_Search_And_JSON_API.jmx | Pass (avg 107 ms, 0% errors) | |
| R-23 | Every run produces a report with screenshots and logs | All TCs | Extent, Log4j2 | ExtentReportExtension, ScreenshotUtil | Done | |
| R-24 | Tests run automatically in CI | All | Jenkins | Jenkinsfile | Ready | |

## Coverage summary

| Area | Requirements | Covered | Coverage |
|---|---|---|---|
| Navigation | R-01 to R-03 | 3 | 100% |
| Form inputs | R-04 to R-09 | 6 | 100% |
| Validation | R-10 to R-14 | 5 | 100% |
| Labels and accessibility | R-15 to R-19 | 5 | 100% |
| Performance | R-20 to R-22 | 3 | 100% |
| Reporting and CI | R-23 to R-24 | 2 | 100% |
| **Total** | **24** | **24** | **100%** |

## Test case to defect mapping

| Defect | Found while testing | Requirement |
|---|---|---|
| DEF-01 Empty first form passes | TC-04, TC-09 | R-04, R-10 |
| DEF-02 Card number accepts letters | TC-08 | R-09 |
| DEF-03 Expiry accepts past dates | TC-08 | R-09 |
| DEF-04 Title radio not required | TC-06, TC-08 | R-07, R-09 |
| DEF-05 Submit returns 405 | TC-04 | R-05 |
| DEF-06 Old URL redirects (301) | TC-01, LT-01 | R-01, R-20 |
