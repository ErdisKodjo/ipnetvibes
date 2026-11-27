import { TestBed } from '@angular/core/testing';
import { FormBuilder } from '@angular/forms';
import { MessagesVueComponent } from './messages-vue.component';

describe('MessagesVueComponent', () => {
  it('affiche une boîte vide en direct', () => {
    TestBed.configureTestingModule({ imports: [MessagesVueComponent] });
    const fixture = TestBed.createComponent(MessagesVueComponent);
    const fb = new FormBuilder();
    fixture.componentRef.setInput('contact', fb.nonNullable.group({ email: '' }));
    fixture.componentRef.setInput('groupe', fb.nonNullable.group({ titre: '', emails: '' }));
    fixture.componentRef.setInput('motif', fb.nonNullable.group({ texte: '' }));
    fixture.componentRef.setInput('brouillon', fb.nonNullable.group({ texte: '' }));
    fixture.detectChanges();
    const texte = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(texte).toContain('En direct');
    expect(texte).toContain('Aucune conversation.');
    expect(texte).toContain('Choisissez une conversation.');
  });
});
