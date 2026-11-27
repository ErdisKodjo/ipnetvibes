function session(role: string): void {
  cy.visit('/', {
    onBeforeLoad(fenetre) {
      fenetre.sessionStorage.setItem('ipnet.session', JSON.stringify({
        accessToken: 'jeton',
        refreshToken: 'rafraichir',
        expiresIn: 900,
        role
      }));
    }
  });
}

Cypress.Commands.add('connecter', (role: string) => {
  session(role);
});

declare global {
  namespace Cypress {
    interface Chainable {
      connecter(role: string): Chainable<void>;
    }
  }
}

export {};
