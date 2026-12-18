const { defineConfig } = require('cypress');

module.exports = defineConfig({
  e2e: {
    baseUrl: 'https://developer.mozilla.org',
    specPattern: 'cypress/e2e/**/*.cy.js',
    supportFile: 'cypress/support/e2e.js',
    viewportWidth: 1440,
    viewportHeight: 900,
    defaultCommandTimeout: 20000,
    pageLoadTimeout: 60000,
    screenshotOnRunFailure: true,
    video: false,
    retries: { runMode: 1, openMode: 0 },
  },
});
