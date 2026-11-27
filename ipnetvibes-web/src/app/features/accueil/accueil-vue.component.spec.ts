import { TestBed } from '@angular/core/testing';
import { FormBuilder } from '@angular/forms';
import { AccueilVueComponent } from './accueil-vue.component';

describe('AccueilVueComponent', () => {
  it('affiche le chargement et les listes vides', () => {
    TestBed.configureTestingModule({ imports: [AccueilVueComponent] });
    const fixture = TestBed.createComponent(AccueilVueComponent);
    const fb = new FormBuilder();
    fixture.componentRef.setInput('creation', fb.nonNullable.group({ nom: '', description: '' }));
    fixture.componentRef.setInput('remise', fb.nonNullable.group({ badgeId: '', email: '' }));
    fixture.detectChanges();
    const texte = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(texte).toContain('Chargement du profil…');
    expect(texte).toContain('Aucun badge obtenu.');
    expect(texte).toContain('Aucune annonce.');
  });
});
