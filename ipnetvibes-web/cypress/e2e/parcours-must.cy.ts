const cours = {
  publicId: 'cours-1',
  nom: 'Réseaux',
  code: 'RES',
  filiereId: 'filiere-1',
  annee: '2026-2027',
  chapitres: []
};

const devoir = {
  publicId: 'devoir-1',
  titre: 'TP routage',
  consigne: 'Rendre le schéma.',
  dateLimite: '2027-04-01T10:00:00Z',
  bareme: 20,
  autoriseRetard: false,
  statut: 'A_RENDRE',
  horodatage: null
};

function ouvrir(role: string, chemin: string): void {
  cy.visit(chemin, {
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

describe('parcours Must', () => {
  beforeEach(() => {
    cy.intercept('GET', '**/api/v1/**', { statusCode: 200, body: [] });
  });

  it('accepte une invitation', () => {
    cy.intercept('POST', '**/api/v1/auth/inscription', {
      accessToken: 'jeton',
      refreshToken: 'rafraichir',
      expiresIn: 900,
      role: 'ETUDIANT'
    }).as('inscription');
    cy.visit('/inscription');
    cy.contains('label', "Jeton d'invitation").find('input').type('jeton-invitation');
    cy.contains('label', 'Nom').find('input').type('Diallo');
    cy.contains('label', 'Prénom').find('input').type('Awa');
    cy.contains('label', 'Mot de passe').find('input').type('Etudiant1');
    cy.contains('button', 'Créer le compte').click();
    cy.wait('@inscription');
    cy.url().should('include', '/accueil');
  });

  it('dépose un devoir', () => {
    cy.intercept('GET', /\/api\/v1\/cours\/cours-1$/, cours);
    cy.intercept('GET', /\/api\/v1\/cours\/cours-1\/devoirs$/, [devoir]);
    cy.intercept('GET', /\/api\/v1\/cours\/cours-1\/moyenne$/, { moyenne: null });
    cy.intercept('POST', '**/devoirs/devoir-1/rendus', { statut: 'RENDU' }).as('depot');
    ouvrir('ETUDIANT', '/cours/cours-1');
    cy.contains('TP routage').parents('li').find('input[type="file"]').selectFile({
      contents: Cypress.Buffer.from('copie'),
      fileName: 'copie.pdf',
      mimeType: 'application/pdf'
    });
    cy.wait('@depot');
    cy.contains('TP routage : RENDU');
  });

  it('publie une note', () => {
    cy.intercept('GET', /\/api\/v1\/cours\/cours-1$/, cours);
    cy.intercept('GET', /\/api\/v1\/annuaire\?email=ada%40ipnet.local$/, {
      publicId: 'etudiant-1',
      nom: 'Lovelace',
      prenom: 'Ada',
      role: 'ETUDIANT'
    });
    cy.intercept('POST', /\/cours\/cours-1\/notes$/, {
      publicId: 'note-1',
      etudiantId: 'etudiant-1',
      valeur: 16,
      bareme: 20,
      publiee: false,
      appreciation: 'Bien'
    }).as('saisie');
    cy.intercept('POST', '**/notes/note-1/publication', {
      publicId: 'note-1',
      etudiantId: 'etudiant-1',
      valeur: 16,
      bareme: 20,
      publiee: true,
      appreciation: 'Bien'
    }).as('publication');
    ouvrir('ENSEIGNANT', '/cours/cours-1');
    cy.contains('label', "E-mail de l'étudiant").find('input').type('ada@ipnet.local');
    cy.contains('button', 'Publier la note').click();
    cy.wait('@saisie');
    cy.wait('@publication');
    cy.contains('Note publiée.');
  });

  it('signale une publication', () => {
    cy.intercept('GET', /\/moi$/, {
      publicId: 'moi-1',
      email: 'awa@ipnet.local',
      nom: 'Diallo',
      prenom: 'Awa',
      role: 'ETUDIANT',
      filiereId: 'filiere-1'
    });
    cy.intercept('GET', /\/api\/v1\/stories$/, []);
    cy.intercept('GET', /\/api\/v1\/fil\/curseur/, {
      contenu: [{
        publicId: 'publication-1',
        auteurId: 'autre-1',
        texte: 'Annonce du club',
        visibilite: 'ETABLISSEMENT',
        creeLe: '2026-11-20T10:00:00Z'
      }],
      curseurDate: '2026-11-20T10:00:00Z',
      curseurId: 'publication-1',
      suite: false
    });
    cy.intercept('GET', /\/api\/v1\/publications\/publication-1\/medias$/, []);
    cy.intercept('GET', /\/api\/v1\/publications\/publication-1\/sondage$/, { statusCode: 404, body: { message: 'absent' } });
    cy.intercept('POST', '**/signalements', { statusCode: 200, body: {} }).as('signalement');
    ouvrir('ETUDIANT', '/fil');
    cy.contains('Annonce du club').parents('li').contains('button', 'Signaler').click();
    cy.get('input[placeholder="Motif"]').type('Contenu hors sujet');
    cy.contains('button', 'Envoyer le signalement').click();
    cy.wait('@signalement');
    cy.contains('Signalement envoyé.');
  });

  it('importe un CSV', () => {
    cy.intercept('GET', '**/etablissement', { nom: 'IPNET', fuseau: 'Europe/Paris', annee: '2026-2027' });
    cy.intercept('GET', '**/filieres', []);
    cy.intercept('GET', '**/signalements', []);
    cy.intercept('POST', '**/imports/comptes', { lignes: [], reussites: 2, erreurs: 0 }).as('import');
    ouvrir('ADMINISTRATIF', '/admin');
    cy.contains('h2', 'Import des comptes').parent().find('input[type="file"]').selectFile({
      contents: Cypress.Buffer.from('email,nom,prenom,role,filiere,groupe'),
      fileName: 'comptes.csv',
      mimeType: 'text/csv'
    });
    cy.contains('button', 'Importer').click();
    cy.wait('@import');
    cy.contains('2 réussite(s), 0 erreur(s).');
  });
});
