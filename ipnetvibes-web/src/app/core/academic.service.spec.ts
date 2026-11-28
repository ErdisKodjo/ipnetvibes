import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { AcademicService } from './academic.service';

describe('AcademicService', () => {
  let academic: AcademicService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    academic = TestBed.inject(AcademicService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('dépose un devoir', () => {
    academic.deposer('devoir-1', new File(['copie'], 'copie.pdf')).subscribe(rendu => {
      expect(rendu.statut).toBe('RENDU');
    });
    const requete = http.expectOne('http://localhost:8081/api/v1/devoirs/devoir-1/rendus');
    expect(requete.request.method).toBe('POST');
    expect(requete.request.body instanceof FormData).toBeTrue();
    requete.flush({ statut: 'RENDU' });
  });

  it('publie une note', () => {
    academic.publierNote('note-1').subscribe(note => {
      expect(note.publiee).toBeTrue();
    });
    const requete = http.expectOne('http://localhost:8081/api/v1/notes/note-1/publication');
    expect(requete.request.method).toBe('POST');
    requete.flush({
      publicId: 'note-1',
      etudiantId: 'etudiant-1',
      valeur: 14,
      bareme: 20,
      publiee: true,
      appreciation: null
    });
  });

  it('liste les cours, avec ou sans étudiant ciblé', () => {
    academic.cours().subscribe();
    const sansEtudiant = http.expectOne('http://localhost:8081/api/v1/cours');
    expect(sansEtudiant.request.params.keys().length).toBe(0);
    sansEtudiant.flush([]);

    academic.cours('etudiant-1').subscribe();
    const avecEtudiant = http.expectOne((requete) =>
      requete.url === 'http://localhost:8081/api/v1/cours' && requete.params.get('etudiantId') === 'etudiant-1');
    avecEtudiant.flush([]);
  });

  it('lit le détail d\'un cours et ses devoirs', () => {
    academic.detail('cours-1').subscribe();
    http.expectOne('http://localhost:8081/api/v1/cours/cours-1').flush({});

    academic.devoirs('cours-1').subscribe();
    http.expectOne('http://localhost:8081/api/v1/cours/cours-1/devoirs').flush([]);
  });

  it('demande notes et moyenne, pour soi ou pour un enfant', () => {
    academic.notes('cours-1').subscribe();
    http.expectOne('http://localhost:8081/api/v1/cours/cours-1/notes').flush([]);

    academic.moyenne('cours-1', 'etudiant-1').subscribe();
    http.expectOne((requete) =>
      requete.url === 'http://localhost:8081/api/v1/cours/cours-1/moyenne' && requete.params.get('etudiantId') === 'etudiant-1')
      .flush({ moyenne: 14 });
  });

  it('exporte l\'emploi du temps en iCal (texte)', () => {
    academic.ical('filiere-1').subscribe(calendrier => {
      expect(calendrier).toContain('BEGIN:VCALENDAR');
    });
    const requete = http.expectOne('http://localhost:8081/api/v1/filieres/filiere-1/seances/ical');
    expect(requete.request.responseType).toBe('text');
    requete.flush('BEGIN:VCALENDAR');
  });

  it('liste les enfants liés (parcours parent)', () => {
    academic.enfants().subscribe();
    http.expectOne('http://localhost:8081/api/v1/enfants').flush([]);
  });

  it('anime un cours : séances, quiz, forum, groupes', () => {
    academic.seances('filiere-1').subscribe();
    http.expectOne('http://localhost:8081/api/v1/filieres/filiere-1/seances').flush([]);

    academic.quiz('cours-1').subscribe();
    http.expectOne('http://localhost:8081/api/v1/cours/cours-1/quiz').flush([]);

    academic.forum('cours-1').subscribe();
    http.expectOne('http://localhost:8081/api/v1/cours/cours-1/forum').flush([]);

    academic.groupesTravail('cours-1').subscribe();
    http.expectOne('http://localhost:8081/api/v1/cours/cours-1/groupes-travail').flush([]);
  });

  it('crée un cours, un chapitre, une ressource', () => {
    academic.creerCours('Systèmes', 'SYS', 'filiere-1', '2026-2027').subscribe();
    const requete = http.expectOne('http://localhost:8081/api/v1/cours');
    expect(requete.request.method).toBe('POST');
    requete.flush({});

    academic.chapitre('cours-1', 'Routage', 1).subscribe();
    http.expectOne('http://localhost:8081/api/v1/cours/cours-1/chapitres').flush({});

    academic.ressource('chapitre-1', 'Polycopié', new File(['x'], 'poly.pdf')).subscribe();
    const ressource = http.expectOne('http://localhost:8081/api/v1/chapitres/chapitre-1/ressources');
    expect(ressource.request.body instanceof FormData).toBeTrue();
    ressource.flush({});
  });

  it('consulte et soumet un quiz', () => {
    academic.consulterQuiz('quiz-1').subscribe();
    http.expectOne('http://localhost:8081/api/v1/quiz/quiz-1').flush({});

    academic.soumettreQuiz('quiz-1', [{ questionId: 'q1', valeur: '42' }]).subscribe();
    const soumission = http.expectOne('http://localhost:8081/api/v1/quiz/quiz-1/tentatives');
    expect(soumission.request.method).toBe('POST');
    soumission.flush({ score: 5, statut: 'TERMINE' });
  });

  it('gère la bibliothèque : liste et dépôt par filière, téléchargement', () => {
    academic.bibliotheque('filiere-1').subscribe();
    http.expectOne('http://localhost:8081/api/v1/filieres/filiere-1/bibliotheque').flush([]);

    academic.deposerDocument('filiere-1', 'Mémoire', new File(['x'], 'memoire.pdf')).subscribe();
    const depot = http.expectOne('http://localhost:8081/api/v1/filieres/filiere-1/bibliotheque');
    expect(depot.request.method).toBe('POST');
    depot.flush({});

    // telechargerDocument déclenche un téléchargement navigateur : on vérifie
    // que la requête blob part bien.
    academic.telechargerDocument({ publicId: 'doc-1', nomFichier: 'memoire.pdf' } as never);
    http.expectOne('http://localhost:8081/api/v1/bibliotheque/doc-1').flush(new Blob(['x']));
  });
});
