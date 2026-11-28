import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { SocialService } from './social.service';

describe('SocialService', () => {
  let social: SocialService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    social = TestBed.inject(SocialService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('signale une publication', () => {
    social.signaler('publication-1', 'Contenu hors sujet').subscribe();
    const requete = http.expectOne('http://localhost:8081/api/v1/signalements');
    expect(requete.request.body).toEqual({
      cibleType: 'PUBLICATION',
      cibleId: 'publication-1',
      motif: 'Contenu hors sujet'
    });
    requete.flush({});
  });

  it('signale un commentaire', () => {
    social.signalerCommentaire('commentaire-1', 'Impoli').subscribe();
    const requete = http.expectOne('http://localhost:8081/api/v1/signalements');
    expect(requete.request.body).toEqual({
      cibleType: 'COMMENTAIRE',
      cibleId: 'commentaire-1',
      motif: 'Impoli'
    });
    requete.flush({});
  });

  it('lit le fil paginé', () => {
    social.fil(0, 10).subscribe();
    http.expectOne((requete) =>
      requete.url === 'http://localhost:8081/api/v1/fil'
      && requete.params.get('page') === '0' && requete.params.get('size') === '10')
      .flush({ contenu: [], page: 0, taille: 10, total: 0 });
  });

  it('publie et modifie une publication (A5)', () => {
    social.publier('Bonjour', 'ETABLISSEMENT').subscribe();
    const publication = http.expectOne('http://localhost:8081/api/v1/publications');
    expect(publication.request.body).toEqual({ texte: 'Bonjour', visibilite: 'ETABLISSEMENT' });
    publication.flush({});

    social.modifierPublication('publication-1', 'Bonjour (corrigé)').subscribe();
    const edition = http.expectOne('http://localhost:8081/api/v1/publications/publication-1');
    expect(edition.request.method).toBe('PATCH');
    expect(edition.request.body).toEqual({ texte: 'Bonjour (corrigé)' });
    edition.flush({});
  });

  it('commente, réagit, retire sa réaction', () => {
    social.commenter('publication-1', 'Bien vu', null).subscribe();
    const commentaire = http.expectOne('http://localhost:8081/api/v1/publications/publication-1/commentaires');
    expect(commentaire.request.body).toEqual({ texte: 'Bien vu', parentId: null });
    commentaire.flush({});

    social.reagir('publication-1', 'AIME').subscribe();
    http.expectOne('http://localhost:8081/api/v1/publications/publication-1/reactions').flush({ type: 'AIME' });

    social.retirerReaction('publication-1').subscribe();
    const retrait = http.expectOne('http://localhost:8081/api/v1/publications/publication-1/reactions');
    expect(retrait.request.method).toBe('DELETE');
    retrait.flush(null);
  });

  it('vit les clubs : liste, adhésion, invitation, mur', () => {
    social.clubs().subscribe();
    http.expectOne('http://localhost:8081/api/v1/clubs').flush([]);

    social.creerClub('Robotique', false).subscribe();
    http.expectOne('http://localhost:8081/api/v1/clubs').flush({});

    social.adhererClub('club-1').subscribe();
    http.expectOne('http://localhost:8081/api/v1/clubs/club-1/adhesions').flush({});

    social.inviterClub('club-1', 'utilisateur-1').subscribe();
    http.expectOne('http://localhost:8081/api/v1/clubs/club-1/membres').flush({});

    social.quitterClub('club-1').subscribe();
    const retrait = http.expectOne('http://localhost:8081/api/v1/clubs/club-1/adhesions');
    expect(retrait.request.method).toBe('DELETE');
    retrait.flush({});

    social.publicationsClub('club-1').subscribe();
    http.expectOne('http://localhost:8081/api/v1/clubs/club-1/publications').flush([]);

    social.publierClub('club-1', 'Réunion jeudi').subscribe();
    http.expectOne('http://localhost:8081/api/v1/clubs/club-1/publications').flush({});
  });

  it('publie et lit les stories', () => {
    social.stories().subscribe();
    http.expectOne('http://localhost:8081/api/v1/stories').flush([]);

    social.publierStory('À la BU', '2026-12-01T10:00:00Z').subscribe();
    const story = http.expectOne('http://localhost:8081/api/v1/stories');
    expect(story.request.body).toEqual({ texte: 'À la BU', expireLe: '2026-12-01T10:00:00Z' });
    story.flush({});
  });

  it('gère les médias et les sondages', () => {
    social.medias('publication-1').subscribe();
    http.expectOne('http://localhost:8081/api/v1/publications/publication-1/medias').flush([]);

    social.joindre('publication-1', new File(['x'], 'photo.png')).subscribe();
    const joint = http.expectOne('http://localhost:8081/api/v1/publications/publication-1/medias');
    expect(joint.request.body instanceof FormData).toBeTrue();
    joint.flush({});

    social.contenuMedia('media-1').subscribe();
    http.expectOne('http://localhost:8081/api/v1/medias/media-1').flush(new Blob(['x']));

    social.sondage('publication-1').subscribe();
    http.expectOne('http://localhost:8081/api/v1/publications/publication-1/sondage').flush({} as never);

    social.creerSondage('publication-1', { question: 'Quel jour ?', cloture: '2026-12-01', options: ['jeudi', 'vendredi'] }).subscribe();
    const sondage = http.expectOne('http://localhost:8081/api/v1/publications/publication-1/sondage');
    expect(sondage.request.method).toBe('POST');
    sondage.flush({} as never);

    social.voter('publication-1', 'option-1').subscribe();
    const vote = http.expectOne('http://localhost:8081/api/v1/publications/publication-1/sondage/votes');
    expect(vote.request.body).toEqual({ optionId: 'option-1' });
    vote.flush({} as never);
  });

  it('vit les événements : création, publication, inscription, clôture, iCal (A14)', () => {
    social.evenements().subscribe();
    http.expectOne('http://localhost:8081/api/v1/evenements').flush([]);

    social.creerEvenement({
      titre: 'Conférence', description: 'Réseaux', lieu: 'Amphi',
      debut: '2026-12-01T10:00:00Z', fin: '2026-12-01T12:00:00Z', capacite: 50
    }).subscribe();
    const creation = http.expectOne('http://localhost:8081/api/v1/evenements');
    expect(creation.request.method).toBe('POST');
    creation.flush({});

    social.publierEvenement('evenement-1').subscribe();
    http.expectOne('http://localhost:8081/api/v1/evenements/evenement-1/publication').flush({});

    social.inscrireEvenement('evenement-1').subscribe();
    http.expectOne('http://localhost:8081/api/v1/evenements/evenement-1/inscriptions').flush({});

    social.cloturerEvenement('evenement-1').subscribe();
    http.expectOne('http://localhost:8081/api/v1/evenements/evenement-1/cloture').flush({});

    social.icalEvenements().subscribe();
    const ical = http.expectOne('http://localhost:8081/api/v1/evenements/ical');
    expect(ical.request.responseType).toBe('text');
    ical.flush('BEGIN:VCALENDAR');
  });
});
