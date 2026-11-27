import { TestBed } from '@angular/core/testing';
import { FormBuilder } from '@angular/forms';
import { AnnuaireVueComponent } from './annuaire-vue.component';

describe('AnnuaireVueComponent', () => {
  it('invite à saisir un e-mail', () => {
    TestBed.configureTestingModule({ imports: [AnnuaireVueComponent] });
    const fixture = TestBed.createComponent(AnnuaireVueComponent);
    fixture.componentRef.setInput('form', new FormBuilder().nonNullable.group({ email: '' }));
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain("Indiquez l'e-mail d'une personne du campus.");
  });

  it('affiche la personne trouvée', () => {
    TestBed.configureTestingModule({ imports: [AnnuaireVueComponent] });
    const fixture = TestBed.createComponent(AnnuaireVueComponent);
    fixture.componentRef.setInput('form', new FormBuilder().nonNullable.group({ email: '' }));
    fixture.componentRef.setInput('cherche', true);
    fixture.componentRef.setInput('personne', {
      publicId: '1',
      nom: 'Admin',
      prenom: 'IPNET',
      role: 'ADMINISTRATEUR'
    });
    fixture.detectChanges();
    const texte = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(texte).toContain('IPNET Admin');
    expect(texte).toContain('ADMINISTRATEUR');
  });
});
