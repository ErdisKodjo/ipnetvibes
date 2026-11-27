import { TestBed } from '@angular/core/testing';
import { TableauVueComponent } from './tableau-vue.component';

describe('TableauVueComponent', () => {
  it('affiche les comptes', () => {
    TestBed.configureTestingModule({ imports: [TableauVueComponent] });
    const fixture = TestBed.createComponent(TableauVueComponent);
    fixture.componentRef.setInput('administrateur', true);
    fixture.componentRef.setInput('chiffres', {
      comptes: 12,
      comptesActifs: 10,
      comptesSuspendus: 2,
      filieres: 1,
      cours: 3,
      publications: 4,
      signalementsOuverts: 0,
      evenementsPublies: 1,
      conversations: 5,
      annonces: 2
    });
    fixture.detectChanges();
    const texte = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(texte).toContain('12');
    expect(texte).toContain('Comptes');
  });
});
