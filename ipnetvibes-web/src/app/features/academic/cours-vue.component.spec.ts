import { TestBed } from '@angular/core/testing';
import { FormBuilder } from '@angular/forms';
import { provideRouter } from '@angular/router';
import { CoursVueComponent } from './cours-vue.component';

describe('CoursVueComponent', () => {
  it('affiche une liste vide', () => {
    TestBed.configureTestingModule({
      imports: [CoursVueComponent],
      providers: [provideRouter([])]
    });
    const fixture = TestBed.createComponent(CoursVueComponent);
    fixture.componentRef.setInput('form', new FormBuilder().nonNullable.group({
      nom: '',
      code: '',
      filiereId: '',
      annee: '2026-2027'
    }));
    fixture.componentRef.setInput('liste', []);
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Aucun cours pour ce compte.');
  });
});
