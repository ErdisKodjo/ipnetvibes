import { Pipe, PipeTransform } from '@angular/core';

/**
 * A6 — découpe un texte de publication en segments cliquables :
 * mentions (@Prenom.Nom) et hashtags (#mot). Le composant affiche
 * chaque segment avec son style ; les hashtags filtrent le fil.
 */
@Pipe({ name: 'segmentsTexte', standalone: true })
export class SegmentsTextePipe implements PipeTransform {
  transform(valeur: string | null | undefined): SegmentTexte[] {
    const texte = valeur ?? '';
    const segments: SegmentTexte[] = [];
    // @Prenom.Nom ou #mot, bornés par des caractères non lettrés.
    const motif = /(@[A-Za-zÀ-ÿ]+\.[A-Za-zÀ-ÿ]+|#[A-Za-zÀ-ÿ0-9_]+)/gu;
    let reste = 0;
    for (const trouve of texte.matchAll(motif)) {
      const debut = trouve.index ?? 0;
      if (debut > reste) {
        segments.push({ genre: 'texte', valeur: texte.slice(reste, debut) });
      }
      segments.push({
        genre: trouve[0].startsWith('@') ? 'mention' : 'hashtag',
        valeur: trouve[0]
      });
      reste = debut + trouve[0].length;
    }
    if (reste < texte.length) {
      segments.push({ genre: 'texte', valeur: texte.slice(reste) });
    }
    return segments;
  }
}

export interface SegmentTexte {
  genre: 'texte' | 'mention' | 'hashtag';
  valeur: string;
}
