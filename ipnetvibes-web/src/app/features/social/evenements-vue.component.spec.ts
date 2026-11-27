import { TestBed } from '@angular/core/testing';
import { FormBuilder } from '@angular/forms';
import { EvenementsVueComponent } from './evenements-vue.component';

describe('EvenementsVueComponent', () => {
  it('affiche une liste vide', () => {
    TestBed.configureTestingModule({ imports: [EvenementsVueComponent] });
    const fixture = TestBed.createComponent(EvenementsVueComponent);
    fixture.componentRef.setInput('form', new FormBuilder().nonNullable.group({
      titre: '',
      description: '',
      lieu: '',
      debut: '',
      fin: '',
      capacite: 20
    }));
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Aucun événement publié.');
  });
});
