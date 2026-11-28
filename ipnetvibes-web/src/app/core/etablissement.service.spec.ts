import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { EtablissementService } from './etablissement.service';

describe('EtablissementService', () => {
  let etablissement: EtablissementService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    etablissement = TestBed.inject(EtablissementService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('charge les informations du campus et mémorise nom, fuseau, année', () => {
    expect(etablissement.nom()).toBe('IPNET');
    etablissement.charger().subscribe();
    const requete = http.expectOne('http://localhost:8081/api/v1/etablissement');
    requete.flush({ publicId: 'e-1', nom: 'IPNET Institut', fuseau: 'Africa/Lome', annee: '2027-2028' });
    expect(etablissement.nom()).toBe('IPNET Institut');
    expect(etablissement.fuseau()).toBe('Africa/Lome');
    expect(etablissement.annee()).toBe('2027-2028');
  });

  it('enregistre les modifications du campus', () => {
    etablissement.enregistrer('IPNET', 'Europe/Paris', '2026-2027').subscribe();
    const requete = http.expectOne('http://localhost:8081/api/v1/etablissement');
    expect(requete.request.method).toBe('PUT');
    expect(requete.request.body).toEqual({ nom: 'IPNET', fuseau: 'Europe/Paris', annee: '2026-2027' });
    requete.flush({ publicId: 'e-1', nom: 'IPNET', fuseau: 'Europe/Paris', annee: '2026-2027' });
    expect(etablissement.annee()).toBe('2026-2027');
  });
});
