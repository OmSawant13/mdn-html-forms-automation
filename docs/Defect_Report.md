# Defect Report: Topic 60, MDN HTML Forms Examples

| Field | Value |
|---|---|
| Application under test | MDN Web Docs: HTML Forms learning module and its live form examples |
| Case-study URL | https://developer.mozilla.org/en-US/docs/Learn/Forms |
| Build / date tested | Live production site, 11 Dec 2026 |
| Environment | macOS, Google Chrome 159 (headless and headed), Selenium 4.27, JUnit 5, Cypress 13, JMeter 5.6.3 |
| Tested by | Om Sawant |
| Total defects | 6 (High 0, Medium 3, Low 3) |

**Severity scale:** High = core feature broken · Medium = wrong behaviour that users or learners will hit · Low = minor or cosmetic, has a workaround.
**Priority scale:** P1 = fix now · P2 = fix in the next release · P3 = fix when convenient.

Each defect was reproduced in a live Chrome session. The HTML5 Constraint Validation API (`checkValidity()`, `validity.*`) was read through Selenium's JavascriptExecutor.

---

## Summary

| ID | Title | Page / widget | Severity | Priority | Status | Related TC |
|---|---|---|---|---|---|---|
| DEF-01 | "Your first form" lets an empty form pass validation | Your first form → live example | Medium | P2 | Open | TC-04, TC-09, CY-01 |
| DEF-02 | Card number field accepts letters and symbols | How to structure a web form → Payment form | Medium | P2 | Open | TC-08 |
| DEF-03 | Expiration date accepts dates in the past | How to structure a web form → Payment form | Medium | P2 | Open | TC-08 |
| DEF-04 | Payment form can be submitted without choosing a Title | How to structure a web form → Payment form | Low | P3 | Open | TC-06, TC-08 |
| DEF-05 | Submitting "Your first form" returns HTTP 405 | Your first form → live example | Low | P3 | Open | TC-04 |
| DEF-06 | Case-study URL is an old link that redirects (301) | /en-US/docs/Learn/Forms | Low | P3 | Open | TC-01, LT-01 |

---

## DEF-01: "Your first form" lets an empty form pass validation

| Field | Details |
|---|---|
| Module | Form inputs / client-side validation |
| URL | https://developer.mozilla.org/en-US/docs/Learn_web_development/Extensions/Forms/Your_first_form (live sample `summary`) |
| Severity / Priority | Medium / P2 |

**Steps to reproduce**
1. Open the "Your first form" page and scroll to the live example.
2. Leave Name, Email and Message empty.
3. Click **Send your message**, or run `document.querySelector('form').checkValidity()`.

**Expected result:** The form is blocked and the browser shows "Please fill out this field".
**Actual result:** `checkValidity()` returns `true`. None of the fields has `required` (`name:false, mail:false, msg:false`), so an empty contact form is sent.
**Suggested fix:** Add `required` to the three fields, so the example teaches good practice.

---

## DEF-02: Card number field accepts letters and symbols

| Field | Details |
|---|---|
| Module | Form validation: Payment form |
| URL | https://developer.mozilla.org/en-US/docs/Learn_web_development/Extensions/Forms/How_to_structure_a_web_form (live sample `building_a_form_structure`) |
| Severity / Priority | Medium / P2 |

**Steps to reproduce**
1. Open the Payment form live example.
2. Type `abcd` (or `12`, or `!!!`) in **Card number**.
3. Check the field with `document.getElementById('number').checkValidity()`.

**Expected result:** Only 13–19 digits are accepted.
**Actual result:** `abcd`, `12` and `!!!` are all valid (`true`). The field is `<input type="tel" required>` with no `pattern`, `minlength` or `maxlength`.
**Suggested fix:** Add `inputmode="numeric" pattern="[0-9]{13,19}"` and an error message.

---

## DEF-03: Expiration date accepts dates in the past

| Field | Details |
|---|---|
| Module | Form validation: Payment form |
| URL | Same as DEF-02 |
| Severity / Priority | Medium / P2 |

**Steps to reproduce**
1. Open the Payment form live example.
2. Type `12/20` in **Expiration date**.
3. Check the field with `checkValidity()`.

**Expected result:** A card that expired in December 2020 is rejected.
**Actual result:** `12/20` is valid. The `pattern="^(0[1-9]|1[0-2])\/([0-9]{2})$"` only checks the MM/YY format: `00/29` is correctly rejected, but past dates are not.
**Suggested fix:** Add a JavaScript check (`setCustomValidity`) that compares the date with the current month.

---

## DEF-04: Payment form can be submitted without choosing a Title

| Field | Details |
|---|---|
| Module | Radio buttons: Payment form |
| URL | Same as DEF-02 |
| Severity / Priority | Low / P3 |

**Steps to reproduce**
1. Open the Payment form live example.
2. Fill every field marked with `*`, but choose no Title (Ace / King / Queen).
3. Check the form with `document.querySelector('form').checkValidity()`.

**Expected result:** If Title is required, the form is blocked. If it is optional, the label says so.
**Actual result:** No radio is checked, yet the form is valid (`formValid=true`). The radio group has no `required` attribute and no "optional" hint.
**Suggested fix:** Add `required` to one radio in the group, or label the group "(optional)".

---

## DEF-05: Submitting "Your first form" returns HTTP 405

| Field | Details |
|---|---|
| Module | Form submission |
| URL | Live sample form `action="/my-handling-form-page"` → `https://<id>.mdnplay.dev/my-handling-form-page` |
| Severity / Priority | Low / P3 (it is a teaching example, but the learner sees an error page) |

**Steps to reproduce**
1. Fill the "Your first form" live example.
2. Click **Send your message** (or POST to the form's `action` URL).

**Expected result:** A "message received" page, or a note that the example does not submit.
**Actual result:** The server answers **405 Method Not Allowed**.
**Suggested fix:** Point the form at a demo endpoint, or stop the submit with JavaScript and show a short message.

---

## DEF-06: Case-study URL is an old link that redirects (301)

| Field | Details |
|---|---|
| Module | Navigation / performance |
| URL | https://developer.mozilla.org/en-US/docs/Learn/Forms |
| Severity / Priority | Low / P3 |

**Steps to reproduce**
1. Run `curl -I https://developer.mozilla.org/en-US/docs/Learn/Forms`.

**Expected result:** HTTP 200 on the page itself.
**Actual result:** HTTP **301** to `/en-US/docs/Learn_web_development/Extensions/Forms`. Every visit through the old link makes an extra round trip (about 0.2 s in our test).
**Suggested fix:** Update the internal and external links to the new URL. The redirect itself works, and TC-01 and LT-01 pass because they follow it.

---

## Test execution summary

| Tool | Scenarios | Passed | Failed |
|---|---|---|---|
| Selenium (POM, JUnit 5) | 18 (6 tagged `critical`) | 18 | 0 |
| Cypress | 1 (CY-01) | 1 | 0 |
| JMeter | 3 (LT-01 load, LT-02 journey, LT-03 spike) | 3 (0% errors) | 0 |

The automated tests pass because they check the behaviour that MDN *documents*. The defects above are gaps found with extra checks during exploratory testing.
