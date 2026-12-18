# Topic 60: MDN HTML Forms Examples — Selenium Java Automation

## 1. Case Study / Problem Statement
- **Topic:** `60. MDN HTML Forms Examples — HTML forms`
- **Target URL (AUT):** https://developer.mozilla.org/en-US/docs/Learn/Forms
- **Automation Scope:** Form inputs, client-side validation, `<label>` associations, and Web Accessibility (a11y) checks
- **Tech Stack:** Java 17+, Selenium WebDriver 4, JUnit 5, Maven, Page Object Model (POM), Extent Reports 5, Log4j2, Cypress 13, Apache JMeter 5.6.3, Jenkins

### Deliverables checklist
| # | Deliverable | Where it is |
|---|---|---|
| 1 | POM framework + 6 critical Selenium scenarios | `src/` (18 tests; the 6 critical ones are tagged `critical`: TC-01, 04, 08, 09, 12, 14) |
| 2 | 1 Cypress scenario | `cypress-tests/cypress/e2e/mdn_first_form.cy.js` (CY-01) |
| 3 | 3 JMeter load tests | `jmeter/LT01_*.jmx`, `LT02_*.jmx`, `LT03_*.jmx` + `jmeter/run-all.sh` |
| 4 | Extent report | `reports/ExtentReport.html` (created on every `mvn test`) |
| 5 | Screenshots + logging | `reports/screenshots/*.png` (every test) and `logs/automation.log` (Log4j2) |
| 6 | Defect report | `docs/Defect_Report.md` (6 defects) |
| 7 | Traceability matrix | `docs/Traceability_Matrix.md` (24 requirements, 100% covered) |
| 8 | Jenkins pipeline | `Jenkinsfile` |

---

## 2. How MDN's Live Form Widgets Work (Important for Viva!)
1. The assigned URL (`https://developer.mozilla.org/en-US/docs/Learn/Forms`) redirects to MDN's official **Web forms** learning module hub (`Learn_web_development/Extensions/Forms`).
2. From this hub, MDN links to its interactive HTML Form example tutorials:
   - **Your first form** (`Your_first_form`) — Live contact form (`Name`, `Email`, `Message` textarea, `Send your message` button).
   - **Basic native form controls** (`Basic_native_form_controls`) — Live checkbox groups (`Carrots`, `Peas`, `Cabbage`) and radio button groups (`Soup`, `Curry`, `Pizza`).
   - **Other form controls** (`Other_form_controls`) — Live `<select>` dropdowns and `<optgroup>` categorized dropdowns.
   - **How to structure a web form** (`How_to_structure_a_web_form`) — Live `<fieldset>` + `<legend>` widgets and a complete structured **Payment Form** (`Title` radios, `Name`, `Email`, `Password`, `Card type` dropdown, `Card number`, `MM/YY` expiration regex).
   - **Client-side form validation** (`Form_validation`) — Live HTML5 & JavaScript Constraint Validation widgets (`required`, regex `pattern="[Bb]anana|[Cc]herry"`, `minlength`/`maxlength`, numeric `min`/`max`, email `typeMismatch`, and custom JS `setCustomValidity()`).
3. On each tutorial page, MDN renders its interactive form widgets inside nested Shadow DOM Web Components (`<mdn-live-sample-result>` → `#shadow-root` → `<mdn-play-runner>` → `#shadow-root` → `<iframe src="https://*.mdnplay.dev/.../runner.html">`). Our `BasePage` locates these live MDN widgets directly from the MDN page and executes real WebDriver interactions against them.

---

## 3. Project Architecture (Page Object Model)
```text
Sft/
├── pom.xml
├── README.md
├── Jenkinsfile                         # CI: build -> Selenium -> Cypress -> JMeter -> publish reports
├── docs/Defect_Report.md
├── docs/Traceability_Matrix.md
├── cypress-tests/                      # CY-01 Cypress scenario (own package.json)
├── jmeter/                             # LT-01..03 .jmx plans + run-all.sh
├── reports/                            # (generated) ExtentReport.html + screenshots/
├── logs/                               # (generated) automation.log
└── src/
    ├── main/java/com/mdn/forms/pages/
    │   ├── BasePage.java               # Explicit waits, Shadow DOM widget discovery, HTML5 ValidityState helpers
    │   ├── MdnFormsHubPage.java        # Main case-study URL (/en-US/docs/Learn/Forms)
    │   ├── MdnFormExamplesPage.java    # Live MDN form input & structure widgets
    │   └── MdnFormValidationPage.java  # Live MDN HTML5 & JS validation widgets
    └── test/java/com/mdn/forms/tests/
        ├── BaseTest.java                       # ChromeDriver setup/teardown, @ExtendWith(ExtentReportExtension)
        ├── MdnHubNavigationTest.java           # TC-01 to TC-03 (Hub & navigation)
        ├── MdnFormInputsTest.java              # TC-04 to TC-08 (All form input controls)
        ├── MdnFormValidationTest.java          # TC-09 to TC-13 (HTML5 & JS validation)
        └── MdnLabelsAndAccessibilityTest.java  # TC-14 to TC-18 (Labels, fieldsets, landmarks, keyboard Tab order)
    test/java/com/mdn/forms/utils/
        ├── ExtentReportExtension.java          # JUnit 5 listener: Extent report + screenshot on pass/fail + logs
        └── ScreenshotUtil.java                 # Saves screenshots to reports/screenshots/
    test/resources/log4j2.xml                   # Logging to console + logs/automation.log
```

---

## 4. How to Run the Project

### Run all 18 tests (Headless mode — default)
```bash
mvn clean test
```

### Run with Visible Chrome Window (Live Demo in front of Examiner / Sir)
```bash
mvn test -Dheadless=false
```

### Run only the 6 critical scenarios
```bash
mvn test -Dgroups=critical
```
After any run, open `reports/ExtentReport.html` (with screenshots) and `logs/automation.log`.

### Cypress (CY-01)
```bash
cd cypress-tests
npm install
npx cypress run --browser chrome     # headless run
npx cypress open                      # visible runner for a live demo
```

### JMeter (LT-01, LT-02, LT-03)
```bash
./jmeter/run-all.sh                   # non-GUI run + HTML dashboard per test in jmeter/results/
jmeter -t jmeter/LT01_Forms_Hub_Load.jmx   # open one in the JMeter GUI
```
| ID | Type | Load | What it hits | Last result |
|---|---|---|---|---|
| LT-01 | Load | 10 users, 10 s ramp-up, 3 loops | Case-study URL (follows the 301) | 30 requests, avg 270 ms, 0% errors |
| LT-02 | User journey | 5 users, 2 loops, 1–3 s think time | Hub → Your first form → Form validation → Structure | 40 requests, avg 238 ms, 0% errors |
| LT-03 | Spike | 20 users in 5 s, 2 loops | Search API + Form_validation index.json | 80 requests, avg 107 ms, 0% errors |

Each plan checks the response code (200), the page text, and the response time. The load is kept small on purpose, because MDN is a real public site.

### Jenkins
Create a **Pipeline** job, choose *Pipeline script from SCM*, and point it at this repository. Jenkins picks up the `Jenkinsfile`.
The agent needs JDK 17+, Maven, Chrome, Node.js and JMeter on its PATH, plus the JUnit and HTML Publisher plugins.
The build publishes the JUnit results, the Extent report and the 3 JMeter dashboards, and archives screenshots and logs.

### Run a Single Test Suite
```bash
mvn test -Dtest=MdnHubNavigationTest
mvn test -Dtest=MdnFormInputsTest
mvn test -Dtest=MdnFormValidationTest
mvn test -Dtest=MdnLabelsAndAccessibilityTest
```

---

## 5. Complete Test Case Matrix (18 Automated Test Cases)

| ID | Suite | Test Case Description | Expected Result |
|----|-------|-----------------------|-----------------|
| **TC-01** | Hub & Navigation | Open `https://developer.mozilla.org/en-US/docs/Learn/Forms` | Page loads MDN *Web forms* guide with `<h1>Web forms</h1>` |
| **TC-02** | Hub & Navigation | Verify tutorial links on MDN Web Forms hub | Lists core tutorials (`Your_first_form`, `Form_validation`, `How_to_structure_a_web_form`, etc.) |
| **TC-03** | Hub & Navigation | Click *Your first form* from hub and inspect live widget | Navigates to tutorial and renders live Name, Email, Message, and Submit controls |
| **TC-04** | Form Inputs | Fill Name, Email, Message `<textarea>` and click Submit | Inputs hold typed values and submit button (`Send your message`) is clickable |
| **TC-05** | Form Inputs | Interact with MDN Checkbox group (`Carrots`, `Peas`, `Cabbage`) | Verifies default `checked` state and independent multi-checkbox toggling |
| **TC-06** | Form Inputs | Interact with MDN Radio group (`Soup`, `Curry`, `Pizza`) | Selecting one radio button automatically deselects the previous choice |
| **TC-07** | Form Inputs | Select options in `<select>` and `<optgroup>` dropdowns | Verifies default selected option (`Cherry`), `<optgroup>` count, and new selection |
| **TC-08** | Form Inputs | Complete MDN structured Payment Form | Fills radio title, name, email, password, card `<select>`, card number, and `MM/YY` expiry |
| **TC-09** | Validation | HTML5 `required` attribute on MDN validation widget | Empty input sets `validity.valueMissing = true` and browser `validationMessage`; valid once filled |
| **TC-10** | Validation | HTML5 `pattern="[Bb]anana\|[Cc]herry"` regex check | `"apple"` triggers `validity.patternMismatch = true`; `"Cherry"` passes validation |
| **TC-11** | Validation | `minlength=6`, `maxlength=6`, and numeric `min=1`/`max=10` | `"fig"` triggers `tooShort`; `"strawberry"` truncates to 6 chars; `0` → `rangeUnderflow`; `25` → `rangeOverflow`; `5` → valid |
| **TC-12** | Validation | Full multi-field MDN validation form | Checks required radio, email `typeMismatch`, age `rangeUnderflow` (`<12`), and full valid form state |
| **TC-13** | Validation | JavaScript Constraint Validation API (`setCustomValidity`) | Invalid email triggers `validity.customError = true` with `"I am expecting an email address!"` |
| **TC-14** | Labels & A11y | Explicit `<label for="id">` association check | Every visible input/textarea in MDN's contact form has a unique non-empty `<label for="id">` |
| **TC-15** | Labels & A11y | Label click hit-area accessibility | Clicking `<label for="mail">` focuses `#mail`; clicking `<label for="size_2">` selects `Medium` radio |
| **TC-16** | Labels & A11y | Semantic `<fieldset>` and `<legend>` grouping | Every `<fieldset>` contains a non-empty descriptive `<legend>` |
| **TC-17** | Labels & A11y | Document language, landmarks, and widget ARIA attributes | `<html lang="en-US">`, visible `<main>` & `<nav>` landmarks, widget `title` and `aria-live="polite"` |
| **TC-18** | Labels & A11y | Keyboard-only sequential `Tab` navigation | Pressing `Tab` moves focus in logical order: `#name` → `#mail` → `#msg` → `Send your message` button |
