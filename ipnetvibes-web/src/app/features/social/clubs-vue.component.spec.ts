import { TestBed } from '@angular/core/testing';
import { FormBuilder } from '@angular/forms';
import { ClubsVueComponent } from './clubs-vue.component';

describe('ClubsVueComponent', () => {
  it('affiche une liste vide', () => {
    TestBed.configureTestingModule({ imports: [ClubsVueComponent] });
    const fixture = TestBed.createComponent(ClubsVueComponent);
    const fb = new FormBuilder();
    fixture.componentRef.setInput('creation', fb.nonNullable.group({ nom: '', prive: false }));
    fixture.componentRef.setInput('messageClub', fb.nonNullable.group({ texte: '' }));
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Aucun club visible.');
  });
});
