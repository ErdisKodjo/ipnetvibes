import { TestBed } from '@angular/core/testing';
import { FormBuilder } from '@angular/forms';
import { AdminVueComponent } from './admin-vue.component';

describe('AdminVueComponent', () => {
  it('réserve la page hors administration', () => {
    TestBed.configureTestingModule({ imports: [AdminVueComponent] });
    const fixture = TestBed.createComponent(AdminVueComponent);
    const fb = new FormBuilder();
    const groupe = () => fb.nonNullable.group({});
    fixture.componentRef.setInput('campus', groupe());
    fixture.componentRef.setInput('lien', groupe());
    fixture.componentRef.setInput('invitation', groupe());
    fixture.componentRef.setInput('annonce', groupe());
    fixture.componentRef.setInput('filiere', groupe());
    fixture.componentRef.setInput('groupe', groupe());
    fixture.componentRef.setInput('compte', groupe());
    fixture.componentRef.setInput('sanction', groupe());
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain("Cette page est réservée à l'administration.");
  });
});
