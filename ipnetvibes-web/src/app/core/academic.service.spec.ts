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
    const requete = http.expectOne('http://localhost:8080/api/v1/devoirs/devoir-1/rendus');
    expect(requete.request.method).toBe('POST');
    expect(requete.request.body instanceof FormData).toBeTrue();
    requete.flush({ statut: 'RENDU' });
  });

  it('publie une note', () => {
    academic.publierNote('note-1').subscribe(note => {
      expect(note.publiee).toBeTrue();
    });
    const requete = http.expectOne('http://localhost:8080/api/v1/notes/note-1/publication');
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
});
