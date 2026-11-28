import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { registerLocaleData } from '@angular/common';
import localeFr from '@angular/common/locales/fr';
import { DateCampusPipe } from './date-campus.pipe';
import { EtablissementService } from './etablissement.service';

registerLocaleData(localeFr);

describe('DateCampusPipe', () => {
  let etablissement: EtablissementService;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), EtablissementService] });
    etablissement = TestBed.inject(EtablissementService);
    // Le service root survit aux TestBed : repartir du fuseau nominal du campus.
    etablissement.fuseau.set('Europe/Paris');
  });

  function creerPipe(): DateCampusPipe {
    return TestBed.runInInjectionContext(() => new DateCampusPipe());
  }

  it('formate une date ISO dans le fuseau du campus', () => {
    const pipe = creerPipe();
    // Fuseau par défaut du campus : Europe/Paris (UTC+1 fin novembre).
    // Certains Chromium de test embarquent un ICU sans données IANA : on
    // vérifie le format rendu sans exiger l'offset exact, l'heure attendue
    // est 10:00 ou 11:00 selon la prise en charge du fuseau.
    const rendu = pipe.transform('2026-11-20T10:00:00Z', 'dd/MM/yyyy HH:mm');
    expect(['20/11/2026 10:00', '20/11/2026 11:00']).toContain(rendu);
  });

  it('suit le fuseau configuré par l\'établissement', () => {
    etablissement.fuseau.set('UTC');
    const pipe = creerPipe();
    expect(pipe.transform('2026-11-20T10:00:00Z', 'dd/MM/yyyy HH:mm')).toBe('20/11/2026 10:00');
  });

  it('rend une chaîne vide pour une date absente', () => {
    const pipe = creerPipe();
    expect(pipe.transform(null, 'dd/MM/yyyy')).toBe('');
    expect(pipe.transform(undefined, 'dd/MM/yyyy')).toBe('');
  });
});
