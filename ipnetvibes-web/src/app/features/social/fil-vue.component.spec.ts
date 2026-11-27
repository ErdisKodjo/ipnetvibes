import { TestBed } from '@angular/core/testing';
import { FormBuilder } from '@angular/forms';
import { FilVueComponent } from './fil-vue.component';

describe('FilVueComponent', () => {
  it('affiche un fil vide', () => {
    TestBed.configureTestingModule({ imports: [FilVueComponent] });
    const fixture = TestBed.createComponent(FilVueComponent);
    const fb = new FormBuilder();
    fixture.componentRef.setInput('form', fb.nonNullable.group({
      texte: '',
      visibilite: 'ETABLISSEMENT',
      avecSondage: false
    }));
    fixture.componentRef.setInput('reponse', fb.nonNullable.group({ texte: '' }));
    fixture.componentRef.setInput('motif', fb.nonNullable.group({ texte: '' }));
    fixture.componentRef.setInput('storyForm', fb.nonNullable.group({ texte: '', expireLe: '' }));
    fixture.detectChanges();
    const texte = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(texte).toContain('Le fil est vide.');
    expect(texte).toContain('Publier la story');
  });
});
