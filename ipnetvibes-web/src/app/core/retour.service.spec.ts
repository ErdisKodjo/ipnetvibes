import { TestBed, fakeAsync, tick } from '@angular/core/testing';
import { RetourService } from './retour.service';

describe('RetourService', () => {
  let retour: RetourService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    retour = TestBed.inject(RetourService);
  });

  it('compte les écritures en cours', () => {
    retour.commencer();
    retour.commencer();
    retour.terminer();
    expect(retour.ecritures()).toBe(1);
    retour.terminer();
    retour.terminer();
    expect(retour.ecritures()).toBe(0);
  });

  it('retire le message au bout de six secondes', fakeAsync(() => {
    retour.annoncer('Cette page est réservée à l\'administration.');
    expect(retour.message()).toBe('Cette page est réservée à l\'administration.');
    tick(6000);
    expect(retour.message()).toBe('');
  }));
});
