import { TestBed } from '@angular/core/testing';
import { FormBuilder } from '@angular/forms';
import { provideRouter } from '@angular/router';
import { CoursDetailVueComponent } from './cours-detail-vue.component';

describe('CoursDetailVueComponent', () => {
  it('affiche un cours sans contenu', () => {
    TestBed.configureTestingModule({
      imports: [CoursDetailVueComponent],
      providers: [provideRouter([])]
    });
    const fixture = TestBed.createComponent(CoursDetailVueComponent);
    const fb = new FormBuilder();
    const groupe = () => fb.nonNullable.group({});
    fixture.componentRef.setInput('cours', {
      publicId: 'cours-1',
      nom: 'Routage',
      code: 'RES-1',
      filiereId: 'filiere-1',
      annee: '2026-2027',
      chapitres: []
    });
    fixture.componentRef.setInput('quizForm', groupe());
    fixture.componentRef.setInput('chapitreForm', groupe());
    fixture.componentRef.setInput('devoirForm', groupe());
    fixture.componentRef.setInput('personneForm', groupe());
    fixture.componentRef.setInput('groupeForm', groupe());
    fixture.componentRef.setInput('questionForm', groupe());
    fixture.componentRef.setInput('reponseForm', groupe());
    fixture.componentRef.setInput('noteForm', groupe());
    fixture.detectChanges();
    const texte = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(texte).toContain('Routage');
    expect(texte).toContain('Aucun chapitre.');
    expect(texte).toContain('Aucun devoir.');
    expect(texte).toContain('Aucun quiz.');
    expect(texte).toContain('Aucun groupe.');
    expect(texte).toContain('Aucune question.');
    expect(texte).toContain('Aucune note visible.');
  });
});
