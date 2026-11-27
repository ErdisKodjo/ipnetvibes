import { TestBed } from '@angular/core/testing';
import { FormBuilder } from '@angular/forms';
import { ProfilVueComponent } from './profil-vue.component';

describe('ProfilVueComponent', () => {
  it('affiche l\'identité et la confidentialité', () => {
    const fb = new FormBuilder();
    TestBed.configureTestingModule({ imports: [ProfilVueComponent] });
    const fixture = TestBed.createComponent(ProfilVueComponent);
    fixture.componentRef.setInput('form', fb.nonNullable.group({ nom: 'Diallo', prenom: 'Awa' }));
    fixture.componentRef.setInput('retrait', fb.nonNullable.group({ motDePasse: '' }));
    fixture.componentRef.setInput('profil', {
      publicId: '1',
      email: 'awa@ipnet.local',
      nom: 'Diallo',
      prenom: 'Awa',
      role: 'ETUDIANT',
      filiereId: null
    });
    fixture.detectChanges();
    const texte = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(texte).toContain('awa@ipnet.local');
    expect(texte).toContain('Confidentialité');
  });
});
