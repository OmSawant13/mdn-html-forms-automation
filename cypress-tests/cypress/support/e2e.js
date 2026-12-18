// MDN's own scripts sometimes throw errors that have nothing to do with our test.
// Don't let those fail the run.
Cypress.on('uncaught:exception', () => false);
