// A3 — matrice de parcours par rôle : chaque rôle vit son parcours réel.
// Étudiant : publier, réagir, commenter, rejoindre un club.
// Enseignant : publier une note, animer le forum, décerner un badge.
// Parent : consulter bulletin et emploi du temps.
// Administratif : importer des comptes, modérer un signalement.
// Garde : un parent ne peut pas ouvrir les pages sociales (horsParent).

const cours = {
  publicId: 'cours-1',
  nom: 'Réseaux',
  code: 'RES',
  filiereId: 'filiere-1',
  annee: '2026-2027',
  chapitres: []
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

describe('matrice des rôles', () => {
  beforeEach(() => {
    cy.intercept('GET', '**/api/v1/**', { statusCode: 200, body: [] });
  });

  it('étudiant : publie, réagit, commente, rejoint un club', () => {
    cy.intercept('GET', /\/api\/v1\/moi$/, {
      publicId: 'moi-1',
      email: 'awa@ipnet.local',
      nom: 'Diallo',
      prenom: 'Awa',
      role: 'ETUDIANT',
      filiereId: 'filiere-1'
    });
    cy.intercept('GET', /\/stories$/, []);
    cy.intercept('GET', /\/fil\/curseur/, {
      contenu: [{
        publicId: 'publication-1',
        auteurId: 'autre-1',
        texte: 'Soirée intégration vendredi',
        visibilite: 'ETABLISSEMENT',
        creeLe: '2026-11-20T10:00:00Z'
      }],
      curseurDate: '2026-11-20T10:00:00Z',
      curseurId: 'publication-1',
      suite: false
    });
    cy.intercept('GET', /\/publications\/publication-1\/medias$/, []);
    cy.intercept('GET', /\/publications\/publication-1\/sondage$/, { statusCode: 404, body: { message: 'absent' } });
    cy.intercept('POST', '**/publications', {
      publicId: 'publication-2',
      auteurId: 'moi-1',
      texte: 'Qui vient au tournoi ?',
      visibilite: 'ETABLISSEMENT',
      creeLe: '2026-11-20T11:00:00Z'
    }).as('publication');
    cy.intercept('POST', '**/publications/publication-1/reactions', { type: 'AIME' }).as('reaction');
    cy.intercept('GET', '**/publications/publication-1/commentaires', []);
    cy.intercept('POST', '**/publications/publication-1/commentaires', {
      publicId: 'commentaire-1',
      parentId: null,
      texte: 'Je suis là !',
      auteurId: 'moi-1'
    }).as('commentaire');

    ouvrir('ETUDIANT', '/fil');
    // Publier
    cy.contains('label', 'Publication').parents('form').find('textarea').type('Qui vient au tournoi ?');
    cy.contains('label', 'Publication').parents('form').contains('button', 'Publier').click();
    cy.wait('@publication');
    // Réagir
    cy.contains('Soirée intégration vendredi').parents('li').contains('button', "J'aime").click();
    cy.wait('@reaction');
    // Commenter
    cy.contains('Soirée intégration vendredi').parents('li').contains('button', 'Commentaires').click();
    cy.get('input[placeholder="Votre commentaire"]').type('Je suis là !');
    cy.get('input[placeholder="Votre commentaire"]').parents('form').contains('button', 'Envoyer').click();
    cy.wait('@commentaire');

    // Rejoindre un club
    cy.intercept('GET', '**/clubs', [{
      publicId: 'club-1',
      nom: 'Club robotique',
      prive: false,
      membre: false,
      membres: 12
    }]);
    cy.intercept('POST', '**/clubs/club-1/adhesions', {
      publicId: 'club-1',
      nom: 'Club robotique',
      prive: false,
      membre: true,
      membres: 13
    }).as('adhesion');
    cy.contains('nav a', 'Clubs').click();
    cy.contains('Club robotique').parents('li').contains('button', 'Rejoindre').click();
    cy.wait('@adhesion');
    cy.contains('Club robotique').parents('li').contains('button', 'Quitter');
  });

  it('enseignant : publie une note, anime le forum, décerne un badge', () => {
    cy.intercept('GET', /\/api\/v1\/cours\/cours-1$/, cours);
    cy.intercept('GET', /\/api\/v1\/cours\/cours-1\/devoirs$/, []);
    cy.intercept('GET', /\/api\/v1\/cours\/cours-1\/moyenne$/, { moyenne: null });
    cy.intercept('GET', /\/api\/v1\/cours\/cours-1\/notes$/, []);
    cy.intercept('GET', '**/api/v1/cours/cours-1/forum', [{
      publicId: 'question-1',
      auteurId: 'etudiant-1',
      nom: 'Lovelace',
      prenom: 'Ada',
      titre: 'Routage statique ?',
      texte: 'Faut-il apprendre les tables ?',
      creeLe: '2026-11-19T09:00:00Z',
      reponses: 0
    }]);
    cy.intercept('POST', '**/forum/question-1/reponses', {
      publicId: 'reponse-1',
      questionId: 'question-1',
      auteurId: 'moi-1',
      texte: 'Oui, pages 12 à 20.',
      creeLe: '2026-11-20T10:00:00Z'
    }).as('reponse');

    ouvrir('ENSEIGNANT', '/cours/cours-1');
    // Animer le forum : répondre à une question
    cy.contains('Routage statique ?').parents('li').contains('button', 'Réponses').click();
    cy.get('input[placeholder="Votre réponse"]').type('Oui, pages 12 à 20.');
    cy.contains('button', 'Répondre').click();
    cy.wait('@reponse');

    // Publier une note
    cy.intercept('GET', /\/annuaire\?email=ada%40ipnet.local$/, {
      publicId: 'etudiant-1',
      nom: 'Lovelace',
      prenom: 'Ada',
      role: 'ETUDIANT'
    });
    cy.intercept('POST', '**/cours/cours-1/notes', {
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
    }).as('publicationNote');
    cy.contains('label', "E-mail de l'étudiant").find('input').type('ada@ipnet.local');
    cy.contains('button', 'Publier la note').click();
    cy.wait('@saisie');
    cy.wait('@publicationNote');
    cy.contains('Note publiée.');

    // Décerner un badge depuis l'accueil
    cy.intercept('GET', /\/api\/v1\/moi$/, {
      publicId: 'moi-1',
      email: 'prof@ipnet.local',
      nom: 'Kessler',
      prenom: 'Marc',
      role: 'ENSEIGNANT'
    });
    cy.intercept('GET', '**/devoirs/jour', []);
    cy.intercept('GET', '**/evenements', []);
    cy.intercept('GET', '**/badges/moi', []).as('mesBadges');
    cy.intercept('GET', '**/badges', []).as('catalogue');
    ouvrir('ENSEIGNANT', '/accueil');
    cy.wait('@mesBadges');
    cy.wait('@catalogue');
    cy.contains('label', 'Nom').find('input').type('Aide précieuse');
    cy.contains('label', 'Description').find('input').type('A apporté son aide au forum');
    cy.intercept('POST', '**/badges', {
      publicId: 'badge-1',
      nom: 'Aide précieuse',
      description: 'A apporté son aide au forum'
    }).as('creation');
    cy.contains('button', 'Créer le badge').click();
    cy.wait('@creation');
  });

  it('parent : consulte le bulletin et l\'emploi du temps de son enfant', () => {
    cy.intercept('GET', /\/api\/v1\/moi$/, {
      publicId: 'parent-1',
      email: 'parent@ipnet.local',
      nom: 'Diallo',
      prenom: 'Binta',
      role: 'PARENT'
    });
    cy.intercept('GET', '**/enfants', [{
      publicId: 'etudiant-1',
      nom: 'Diallo',
      prenom: 'Awa',
      role: 'ETUDIANT'
    }]).as('enfants');
    cy.intercept('GET', '**/api/v1/cours?etudiantId=etudiant-1', [{
      publicId: 'cours-1',
      nom: 'Réseaux',
      code: 'RES',
      filiereId: 'filiere-1',
      annee: '2026-2027',
      chapitres: []
    }]).as('coursEnfant');
    cy.intercept('GET', '**/api/v1/cours/cours-1/notes*', [{
      publicId: 'note-1',
      etudiantId: 'etudiant-1',
      valeur: 16,
      bareme: 20,
      publiee: true,
      appreciation: 'Bien'
    }]).as('notes');
    cy.intercept('GET', '**/api/v1/cours/cours-1/moyenne*', { moyenne: 16 }).as('moyenne');

    ouvrir('PARENT', '/bulletin');
    cy.wait('@enfants');
    cy.wait('@coursEnfant');
    cy.wait('@notes');
    cy.wait('@moyenne');
    cy.contains('h2', 'Réseaux');
    cy.contains('16/20');

    // Emploi du temps de l'enfant
    cy.intercept('GET', '**/filieres', []);
    cy.intercept('GET', '**/filieres/*/seances**', []);
    cy.contains('nav a', 'Emploi du temps').click();
    cy.url().should('include', '/emploi');
    cy.contains('h1', 'Emploi du temps');
  });

  it('administratif : importe des comptes et consulte les signalements', () => {
    cy.intercept('GET', '**/etablissement', { nom: 'IPNET', fuseau: 'Europe/Paris', annee: '2026-2027' });
    cy.intercept('GET', '**/filieres', []);
    cy.intercept('GET', '**/signalements', [{
      publicId: 'signalement-1',
      motif: 'Contenu hors sujet',
      statut: 'OUVERT'
    }]);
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

  it('la garde horsParent renvoie un parent vers l\'accueil', () => {
    ouvrir('PARENT', '/fil');
    cy.url().should('include', '/accueil');
    cy.contains('Cette page est réservée au campus.');

    ouvrir('PARENT', '/clubs');
    cy.url().should('include', '/accueil');
  });
});

describe('vague 3 — hashtags, curseur, anonymisation', () => {
  beforeEach(() => {
    cy.intercept('GET', '**/api/v1/**', { statusCode: 200, body: [] });
  });

  it('filtre le fil par hashtag cliqué (A6) et charge la suite par curseur (A4)', () => {
    cy.intercept('GET', /\/api\/v1\/moi$/, {
      publicId: 'moi-1', email: 'awa@ipnet.local', nom: 'Diallo', prenom: 'Awa',
      role: 'ETUDIANT', filiereId: 'filiere-1'
    });
    cy.intercept('GET', '**/stories', []);
    // Première page : deux publications, le serveur signale une suite (A4).
    cy.intercept('GET', /\/fil\/curseur\?taille=10$/, {
      contenu: [
        {
          publicId: 'publication-1', auteurId: 'autre-1',
          texte: 'Le grand tournoi #sport de fin d\'année',
          visibilite: 'ETABLISSEMENT', creeLe: '2026-11-20T10:00:00Z'
        },
        {
          publicId: 'publication-2', auteurId: 'autre-1',
          texte: 'Réunion club robotique #robotique',
          visibilite: 'ETABLISSEMENT', creeLe: '2026-11-19T10:00:00Z'
        }
      ],
      curseurDate: '2026-11-19T10:00:00Z',
      curseurId: 'publication-2',
      suite: true
    }).as('premierePage');
    cy.intercept('GET', '**/publications/publication-1/medias', []);
    cy.intercept('GET', '**/publications/publication-2/medias', []);
    cy.intercept('GET', '**/publications/publication-1/sondage', { statusCode: 404, body: {} });
    cy.intercept('GET', '**/publications/publication-2/sondage', { statusCode: 404, body: {} });

    ouvrir('ETUDIANT', '/fil');
    cy.wait('@premierePage');
    cy.contains('Le grand tournoi');

    // A6 — cliquer le hashtag filtre le fil.
    cy.intercept('GET', /\/fil\/curseur\?taille=10&hashtag=sport$/, {
      contenu: [{
        publicId: 'publication-1', auteurId: 'autre-1',
        texte: 'Le grand tournoi #sport de fin d\'année',
        visibilite: 'ETABLISSEMENT', creeLe: '2026-11-20T10:00:00Z'
      }],
      curseurDate: '2026-11-20T10:00:00Z',
      curseurId: 'publication-1',
      suite: false
    }).as('filtreSport');
    cy.contains('button.hashtag', '#sport').click();
    cy.wait('@filtreSport');
    cy.contains('Fil filtré par #sport');
    // La publication sans le hashtag n'est plus là.
    cy.contains('Réunion club robotique').should('not.exist');

    // A6 — retirer le filtre ramène tout.
    cy.intercept('GET', /\/fil\/curseur\?taille=10$/, {
      contenu: [
        {
          publicId: 'publication-1', auteurId: 'autre-1',
          texte: 'Le grand tournoi #sport de fin d\'année',
          visibilite: 'ETABLISSEMENT', creeLe: '2026-11-20T10:00:00Z'
        },
        {
          publicId: 'publication-2', auteurId: 'autre-1',
          texte: 'Réunion club robotique #robotique',
          visibilite: 'ETABLISSEMENT', creeLe: '2026-11-19T10:00:00Z'
        }
      ],
      curseurDate: '2026-11-19T10:00:00Z',
      curseurId: 'publication-2',
      suite: true
    }).as('sansFiltre');
    cy.contains('button', 'Retirer le filtre').click();
    cy.wait('@sansFiltre');
    cy.contains('Réunion club robotique');
  });

  it('anonymise un compte depuis l\'administration (A9)', () => {
    cy.intercept('GET', '**/etablissement', { nom: 'IPNET', fuseau: 'Europe/Paris', annee: '2026-2027' });
    cy.intercept('GET', '**/filieres', []);
    cy.intercept('GET', '**/signalements', []);
    cy.intercept('GET', '**/annuaire**', {
      publicId: 'etudiant-1', nom: 'Diallo', prenom: 'Awa', role: 'ETUDIANT'
    });
    cy.intercept('POST', '**/comptes/etudiant-1/anonymisation', { statusCode: 200, body: {} }).as('anonymisation');
    ouvrir('ADMINISTRATEUR', '/admin');
    cy.contains('h2', 'Compte').parents('section').contains('label', 'E-mail').find('input').type('aya@ipnet.local');
    cy.contains('button', 'Anonymiser…').click();
    cy.contains('L\'anonymisation est définitive');
    cy.contains('button', 'Confirmer l\'anonymisation').click();
    cy.wait('@anonymisation');
    cy.contains('est anonymisé');
  });
});

describe('vague 4 — brouillon local du compositeur (A17)', () => {
  it('reprend un brouillon laissé dans le compositeur après un rechargement', () => {
    cy.intercept('GET', '**/api/v1/moi', {
      publicId: 'moi-1', email: 'awa@ipnet.local', nom: 'Diallo', prenom: 'Awa',
      role: 'ETUDIANT', filiereId: 'filiere-1'
    });
    cy.intercept('GET', '**/stories', []);
    cy.intercept('GET', /\/fil\/curseur/, {
      contenu: [], curseurDate: null, curseurId: null, suite: false
    });

    // L'étudiant commence à écrire puis quitte la page.
    ouvrir('ETUDIANT', '/fil');
    cy.contains('label', 'Publication').find('textarea').type('Mon brouillon de billet pour le club robotique');
    cy.reload();

    // Au retour, le brouillon est restauré et signalé.
    cy.contains('label', 'Publication').find('textarea').should('have.value', 'Mon brouillon de billet pour le club robotique');
    cy.contains('Brouillon repris là où vous l\'aviez laissé');

    // « Effacer » vide le compositeur et le brouillon.
    cy.contains('button', 'Effacer').click();
    cy.contains('label', 'Publication').find('textarea').should('have.value', '');
    cy.reload();
    cy.contains('label', 'Publication').find('textarea').should('have.value', '');
  });
});
