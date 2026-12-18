/**
 * CY-01: Fill and validate MDN's live "Your first form" contact form.
 *
 * MDN renders each live example inside a Shadow DOM web component:
 *   <mdn-live-sample-result> -> #shadow-root -> <mdn-play-runner> -> #shadow-root -> <iframe>
 * The iframe is served from a different domain (*.mdnplay.dev), so we read its URL
 * from the Shadow DOM and then work with the form inside cy.origin().
 */
const FIRST_FORM = '/en-US/docs/Learn_web_development/Extensions/Forms/Your_first_form';

describe('CY-01: MDN "Your first form" - fill inputs and check HTML5 validation', () => {
  it('opens the live contact form, checks labels, fills it and validates the email field', () => {
    cy.visit(FIRST_FORM);
    cy.get('main h1').should('contain.text', 'Your first form');

    // Find the live sample runner iframe inside the Shadow DOM and wait until it has its real URL
    cy.get('mdn-live-sample-result')
      .filter((_, el) => el.liveId === 'summary' || el.getAttribute('live-id') === 'summary')
      .first()
      .scrollIntoView()
      .shadow()
      .find('mdn-play-runner')
      .shadow()
      .find('iframe')
      .should('have.attr', 'src')
      .and('include', 'state=')
      .then((src) => {
        const origin = new URL(src).origin;
        cy.log(`Live form runs at ${origin}`);

        cy.origin(origin, { args: { src } }, ({ src }) => {
          cy.visit(src);

          // Opened on its own, the mdnplay.dev runner first shows a
          // "Caution: This is a demo page" screen. Click Continue to reach the form.
          cy.get('body').then(($body) => {
            const btn = [...$body.find('button, a')].find((el) => el.innerText.trim() === 'Continue');
            if (btn) {
              cy.wrap(btn).click();
            }
          });
          cy.get('#name', { timeout: 20000 }).should('be.visible');

          // 1. Every control has a visible <label for=...>
          cy.get('label[for="name"]').should('be.visible').and('contain.text', 'Name');
          cy.get('label[for="mail"]').should('be.visible').and('contain.text', 'Email');
          cy.get('label[for="msg"]').should('be.visible').and('contain.text', 'Message');

          // 2. A wrong email is rejected by the browser (typeMismatch)
          cy.get('#mail').clear().type('not-an-email');
          cy.get('#mail').then(($el) => {
            expect($el[0].validity.typeMismatch, 'typeMismatch for "not-an-email"').to.be.true;
            expect($el[0].checkValidity()).to.be.false;
          });

          // 3. Fill the whole form with valid data
          cy.get('#name').clear().type('Om Sawant').should('have.value', 'Om Sawant');
          cy.get('#mail').clear().type('om.sawant@example.com');
          cy.get('#mail').then(($el) => expect($el[0].checkValidity(), 'valid email').to.be.true);
          cy.get('#msg').clear().type('Hello from Cypress!').should('have.value', 'Hello from Cypress!');

          // 4. Submit button is there and ready to click
          cy.get('button[type="submit"]').should('be.visible').and('contain.text', 'Send your message')
            .and('not.be.disabled');
          cy.screenshot('CY-01_filled_form');
        });
      });
  });
});
