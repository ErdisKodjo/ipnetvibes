import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { AdminService } from './admin.service';

describe('AdminService', () => {
  let admin: AdminService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    admin = TestBed.inject(AdminService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('envoie une invitation', () => {
    admin.inviter('ada@ipnet.local', 'ETUDIANT', null).subscribe(reponse => {
      expect(reponse.token).toBe('jeton-1');
    });
    const requete = http.expectOne('http://localhost:8080/api/v1/auth/invitations');
    expect(requete.request.body).toEqual({
      email: 'ada@ipnet.local',
      role: 'ETUDIANT',
      filiereId: null,
      groupeId: null
    });
    requete.flush({ token: 'jeton-1', message: 'Invitation valable 7 jours' });
  });

  it('importe un fichier CSV', () => {
    admin.importer(new File(['email'], 'comptes.csv', { type: 'text/csv' })).subscribe(rapport => {
      expect(rapport.reussites).toBe(1);
    });
    const requete = http.expectOne('http://localhost:8080/api/v1/imports/comptes');
    expect(requete.request.body instanceof FormData).toBeTrue();
    requete.flush({ lignes: [], reussites: 1, erreurs: 0 });
  });
});
