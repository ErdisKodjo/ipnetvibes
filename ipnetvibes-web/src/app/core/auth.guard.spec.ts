import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router, UrlTree } from '@angular/router';
import { administration, authGuard, horsParent, statistiques } from './auth.guard';
import { RetourService } from './retour.service';

describe('gardes de navigation', () => {
  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient()]
    });
  });

  afterEach(() => sessionStorage.clear());

  it('renvoie une session absente vers la connexion', () => {
    const resultat = TestBed.runInInjectionContext(() => authGuard(route(), etat()));
    expect(chemin(resultat)).toBe('/connexion');
  });

  it('laisse passer une session ouverte', () => {
    memoriser('ETUDIANT');
    expect(TestBed.runInInjectionContext(() => authGuard(route(), etat()))).toBeTrue();
  });

  it('ramène un parent vers l\'accueil avec un message', () => {
    memoriser('PARENT');
    const resultat = TestBed.runInInjectionContext(() => horsParent(route(), etat()));
    expect(chemin(resultat)).toBe('/accueil');
    expect(TestBed.inject(RetourService).message()).toBe('Cette page est réservée au campus.');
  });

  it('réserve l\'administration au personnel', () => {
    memoriser('ETUDIANT');
    const resultat = TestBed.runInInjectionContext(() => administration(route(), etat()));
    expect(chemin(resultat)).toBe('/accueil');
    expect(TestBed.inject(RetourService).message()).toBe('Cette page est réservée à l\'administration.');
  });

  it('ouvre le tableau à l\'administrateur', () => {
    memoriser('ADMINISTRATEUR');
    expect(TestBed.runInInjectionContext(() => statistiques(route(), etat()))).toBeTrue();
  });

  function memoriser(role: string): void {
    sessionStorage.setItem('ipnet.session', JSON.stringify({
      accessToken: 'jeton',
      refreshToken: 'rafraichir',
      expiresIn: 900,
      role
    }));
  }

  function chemin(resultat: unknown): string {
    return TestBed.inject(Router).serializeUrl(resultat as UrlTree);
  }

  function route(): never {
    return {} as never;
  }

  function etat(): never {
    return {} as never;
  }
});
