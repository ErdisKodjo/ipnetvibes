import { TestBed } from '@angular/core/testing';
import { FormBuilder } from '@angular/forms';
import { ParametresVueComponent } from './parametres-vue.component';

describe('ParametresVueComponent', () => {
  it('affiche les trois canaux', () => {
    TestBed.configureTestingModule({ imports: [ParametresVueComponent] });
    const fixture = TestBed.createComponent(ParametresVueComponent);
    fixture.componentRef.setInput('preferences', new FormBuilder().nonNullable.group({
      email: true,
      push: false,
      digest: false
    }));
    fixture.detectChanges();
    const texte = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(texte).toContain('Recevoir par e-mail');
    expect(texte).toContain('Notifications push');
    expect(texte).toContain('Résumé groupé');
  });
});
