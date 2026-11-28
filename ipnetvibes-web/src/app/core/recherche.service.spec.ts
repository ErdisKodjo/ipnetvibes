import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { RechercheService } from './recherche.service';

describe('RechercheService (A2)', () => {
  let recherche: RechercheService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    recherche = TestBed.inject(RechercheService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('cherche avec le terme en paramètre q', () => {
    recherche.chercher('exposé').subscribe(resultat => {
      expect(resultat.publications.length).toBe(1);
      expect(resultat.clubs.length).toBe(0);
    });
    const requete = http.expectOne((r) =>
      r.url === 'http://localhost:8081/api/v1/recherche' && r.params.get('q') === 'exposé');
    expect(requete.request.method).toBe('GET');
    requete.flush({
      publications: [{ publicId: 'p-1', auteurId: 'a-1', texte: 'Exposé réseaux', visibilite: 'ETABLISSEMENT' }],
      clubs: [],
      evenements: [],
      forum: []
    });
  });

  it('propage les quatre groupes de résultats', () => {
    recherche.chercher('club').subscribe(resultat => {
      expect(resultat.clubs[0].nom).toBe('Club robotique');
      expect(resultat.evenements[0].titre).toBe('Conférence');
      expect(resultat.forum[0].titre).toBe('Routage');
      expect(resultat.publications.length).toBe(0);
    });
    http.expectOne((r) => r.url === 'http://localhost:8081/api/v1/recherche').flush({
      publications: [],
      clubs: [{ publicId: 'c-1', nom: 'Club robotique', membre: false }],
      evenements: [{ publicId: 'e-1', titre: 'Conférence', lieu: 'Amphi', debut: '2026-12-01T10:00:00Z' }],
      forum: [{ publicId: 'q-1', coursId: 'cours-1', titre: 'Routage', texte: 'Comment ?' }]
    });
  });
});
