import { TestBed } from '@angular/core/testing';
import { FormBuilder } from '@angular/forms';
import { EmploiVueComponent } from './emploi-vue.component';

describe('EmploiVueComponent', () => {
  it('affiche une semaine vide', () => {
    TestBed.configureTestingModule({ imports: [EmploiVueComponent] });
    const fixture = TestBed.createComponent(EmploiVueComponent);
    fixture.componentRef.setInput('form', new FormBuilder().nonNullable.group({
      coursId: '',
      salle: '',
      jour: 'LUNDI',
      heureDebut: '08:00',
      heureFin: '10:00'
    }));
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Aucune séance planifiée.');
  });
});
