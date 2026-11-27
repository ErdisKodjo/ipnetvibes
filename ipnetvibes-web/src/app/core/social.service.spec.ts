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
    const requete = http.expectOne('http://localhost:8080/api/v1/signalements');
    expect(requete.request.body).toEqual({
      cibleType: 'PUBLICATION',
      cibleId: 'publication-1',
      motif: 'Contenu hors sujet'
    });
    requete.flush({});
  });
});
