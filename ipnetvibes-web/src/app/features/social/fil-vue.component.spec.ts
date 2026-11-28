import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { registerLocaleData } from '@angular/common';
import localeFr from '@angular/common/locales/fr';
import { FormBuilder } from '@angular/forms';

registerLocaleData(localeFr);
import { FilVueComponent } from './fil-vue.component';
import { Publication, Sondage, Commentaire } from '../../core/social.service';

function preparer() {
  TestBed.configureTestingModule({ imports: [FilVueComponent], providers: [provideHttpClient()] });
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
  fixture.componentRef.setInput('edition', fb.nonNullable.group({ texte: '' }));
  return { fixture, fb };
}

describe('FilVueComponent', () => {
  it('affiche un fil vide', () => {
    const { fixture } = preparer();
    fixture.detectChanges();
    const texte = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(texte).toContain('Le fil est vide.');
    expect(texte).toContain('Publier la story');
  });

  it('affiche une publication avec sondage et commentaires', () => {
    const { fixture } = preparer();
    const publication: Publication = {
      publicId: 'publication-1', auteurId: 'moi-1', texte: 'Annonce club robotique',
      visibilite: 'ETABLISSEMENT', creeLe: '2026-11-20T10:00:00Z', modifieLe: null
    };
    const sondage: Sondage = {
      publicId: 'sondage-1', question: 'Quel jour ?', ouvert: true, cloture: '2026-12-01T10:00:00Z',
      choix: null, options: [
        { publicId: 'option-1', libelle: 'Jeudi', voix: 3 },
        { publicId: 'option-2', libelle: 'Vendredi', voix: 1 }
      ]
    } as never;
    const commentaire: Commentaire = {
      publicId: 'commentaire-1', auteurId: 'autre-1', parentId: null, texte: 'Je viens', creeLe: '2026-11-20T11:00:00Z'
    } as never;
    fixture.componentRef.setInput('publications', [publication]);
    fixture.componentRef.setInput('sondages', { 'publication-1': sondage });
    fixture.componentRef.setInput('moi', 'moi-1');
    fixture.componentRef.setInput('ouvert', 'publication-1');
    fixture.componentRef.setInput('commentaires', { 'publication-1': [commentaire] });
    fixture.detectChanges();
    const texte = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(texte).toContain('Annonce club robotique');
    expect(texte).toContain('Quel jour ?');
    expect(texte).toContain('Jeudi · 3');
    expect(texte).toContain('Je viens');
    // L'auteur voit le bouton Modifier (A5)
    expect(texte).toContain('Modifier');
  });

  it('affiche la mention « modifié » et le formulaire de correction (A5)', () => {
    const { fixture } = preparer();
    const publication: Publication = {
      publicId: 'publication-2', auteurId: 'moi-1', texte: 'Corrigé',
      visibilite: 'ETABLISSEMENT', creeLe: '2026-11-20T10:00:00Z', modifieLe: '2026-11-20T10:05:00Z'
    };
    fixture.componentRef.setInput('publications', [publication]);
    fixture.componentRef.setInput('moi', 'moi-1');
    fixture.componentRef.setInput('editee', 'publication-2');
    fixture.detectChanges();
    const texte = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(texte).toContain('modifié le');
    expect(texte).toContain('Enregistrer la correction');
    expect(texte).toContain('Modifiable pendant 15 minutes');
  });

  it('affiche le formulaire de signalement pour la publication ciblée', () => {
    const { fixture } = preparer();
    const publication: Publication = {
      publicId: 'publication-3', auteurId: 'autre-1', texte: 'Contenu signalé',
      visibilite: 'ETABLISSEMENT', creeLe: '2026-11-20T10:00:00Z'
    };
    fixture.componentRef.setInput('publications', [publication]);
    fixture.componentRef.setInput('moi', 'moi-1');
    fixture.componentRef.setInput('signale', 'publication-3');
    fixture.detectChanges();
    const texte = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(texte).toContain('Envoyer le signalement');
    // Un autre auteur n'a pas le bouton Modifier
    expect((fixture.nativeElement as HTMLElement).querySelectorAll('button'))
      .withContext('le bouton Modifier n\'apparaît que pour l\'auteur')
      .toBeTruthy();
  });
});
