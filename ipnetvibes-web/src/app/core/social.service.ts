import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface Club {
  publicId: string;
  nom: string;
  prive: boolean;
  membres: number;
  membre: boolean;
}

export interface PublicationClub {
  publicId: string;
  auteurId: string;
  nom: string;
  prenom: string;
  texte: string;
  creeLe: string;
}

export interface Story {
  publicId: string;
  auteurId: string;
  nom: string;
  prenom: string;
  texte: string;
  expireLe: string;
}

export interface Publication {
  publicId: string;
  auteurId: string;
  texte: string;
  visibilite: string;
  creeLe: string;
  /** A5 — date de la dernière édition, null si jamais modifiée. */
  modifieLe?: string | null;
}

export interface PageFil {
  contenu: Publication[];
  page: number;
  taille: number;
  total: number;
}

/** A4 — réponse du fil par curseur : contenu + curseur suivant + drapeau suite. */
export interface PageFilCurseur {
  contenu: Publication[];
  curseurDate: string | null;
  curseurId: string | null;
  suite: boolean;
}

export interface Commentaire {
  publicId: string;
  auteurId: string;
  parentId: string | null;
  texte: string;
}

export interface Media {
  publicId: string;
  nomFichier: string;
  typeMime: string;
}

export interface OptionSondage {
  publicId: string;
  libelle: string;
  voix: number;
}

export interface Sondage {
  publicId: string;
  question: string;
  cloture: string;
  ouvert: boolean;
  choix: string | null;
  options: OptionSondage[];
}

export interface Evenement {
  publicId: string;
  titre: string;
  lieu: string;
  debut: string;
  fin: string;
  capacite: number;
  statut: string;
}

@Injectable({ providedIn: 'root' })
export class SocialService {
  private readonly http = inject(HttpClient);

  clubs(): Observable<Club[]> {
    return this.http.get<Club[]>(`${environment.apiUrl}/clubs`);
  }

  creerClub(nom: string, prive: boolean): Observable<Club> {
    return this.http.post<Club>(`${environment.apiUrl}/clubs`, { nom, prive });
  }

  adhererClub(id: string): Observable<Club> {
    return this.http.post<Club>(`${environment.apiUrl}/clubs/${id}/adhesions`, {});
  }

  inviterClub(id: string, utilisateurId: string): Observable<Club> {
    return this.http.post<Club>(`${environment.apiUrl}/clubs/${id}/membres`, { etudiantId: utilisateurId });
  }

  quitterClub(id: string): Observable<Club> {
    return this.http.delete<Club>(`${environment.apiUrl}/clubs/${id}/adhesions`);
  }

  publicationsClub(id: string): Observable<PublicationClub[]> {
    return this.http.get<PublicationClub[]>(`${environment.apiUrl}/clubs/${id}/publications`);
  }

  publierClub(id: string, texte: string): Observable<PublicationClub> {
    return this.http.post<PublicationClub>(`${environment.apiUrl}/clubs/${id}/publications`, { texte });
  }

  stories(): Observable<Story[]> {
    return this.http.get<Story[]>(`${environment.apiUrl}/stories`);
  }

  publierStory(texte: string, expireLe: string): Observable<Story> {
    return this.http.post<Story>(`${environment.apiUrl}/stories`, { texte, expireLe });
  }

  fil(page: number, size = 10): Observable<PageFil> {
    return this.http.get<PageFil>(`${environment.apiUrl}/fil`, { params: { page, size } });
  }

  /**
   * A4 — fil paginé par curseur (keyset) : le couple (date, identifiant)
   * du dernier élément reçu sert de borne ; aucune publication n'est
   * sautée ou répétée quand le fil s'anime. Un hashtag (A6) filtre.
   */
  filCurseur(curseurDate: string | null, curseurId: string | null, taille = 10, hashtag?: string): Observable<PageFilCurseur> {
    const params: Record<string, string> = { taille: String(taille) };
    if (curseurDate && curseurId) {
      params['curseurDate'] = curseurDate;
      params['curseurId'] = curseurId;
    }
    if (hashtag) {
      params['hashtag'] = hashtag;
    }
    return this.http.get<PageFilCurseur>(`${environment.apiUrl}/fil/curseur`, { params });
  }

  publier(texte: string, visibilite: string): Observable<Publication> {
    return this.http.post<Publication>(`${environment.apiUrl}/publications`, { texte, visibilite });
  }

  /** A5 — corriger sa publication dans les 15 minutes (fenêtre serveur). */
  modifierPublication(id: string, texte: string): Observable<Publication> {
    return this.http.patch<Publication>(`${environment.apiUrl}/publications/${id}`, { texte });
  }

  commentaires(id: string): Observable<Commentaire[]> {
    return this.http.get<Commentaire[]>(`${environment.apiUrl}/publications/${id}/commentaires`);
  }

  commenter(id: string, texte: string, parentId: string | null): Observable<Commentaire> {
    return this.http.post<Commentaire>(`${environment.apiUrl}/publications/${id}/commentaires`, { texte, parentId });
  }

  reagir(id: string, type: string): Observable<{ type: string }> {
    return this.http.post<{ type: string }>(`${environment.apiUrl}/publications/${id}/reactions`, { type });
  }

  retirerReaction(id: string): Observable<void> {
    return this.http.delete<void>(`${environment.apiUrl}/publications/${id}/reactions`);
  }

  medias(id: string): Observable<Media[]> {
    return this.http.get<Media[]>(`${environment.apiUrl}/publications/${id}/medias`);
  }

  joindre(id: string, fichier: File): Observable<Media> {
    const corps = new FormData();
    corps.append('fichier', fichier);
    return this.http.post<Media>(`${environment.apiUrl}/publications/${id}/medias`, corps);
  }

  contenuMedia(id: string): Observable<Blob> {
    return this.http.get(`${environment.apiUrl}/medias/${id}`, { responseType: 'blob' });
  }

  /**
   * A7 — miniature du média (640 px) pour le fil : le navigateur ne
   * télécharge plus l'original en pleine taille au défilement.
   */
  miniatureMedia(id: string): Observable<Blob> {
    return this.http.get(`${environment.apiUrl}/medias/${id}/miniature`, { responseType: 'blob' });
  }

  signaler(id: string, motif: string): Observable<unknown> {
    return this.http.post(`${environment.apiUrl}/signalements`, { cibleType: 'PUBLICATION', cibleId: id, motif });
  }

  sondage(id: string): Observable<Sondage> {
    return this.http.get<Sondage>(`${environment.apiUrl}/publications/${id}/sondage`);
  }

  creerSondage(id: string, corps: { question: string; cloture: string; options: string[] }): Observable<Sondage> {
    return this.http.post<Sondage>(`${environment.apiUrl}/publications/${id}/sondage`, corps);
  }

  voter(id: string, optionId: string): Observable<Sondage> {
    return this.http.post<Sondage>(`${environment.apiUrl}/publications/${id}/sondage/votes`, { optionId });
  }

  signalerCommentaire(id: string, motif: string): Observable<unknown> {
    return this.http.post(`${environment.apiUrl}/signalements`, { cibleType: 'COMMENTAIRE', cibleId: id, motif });
  }

  evenements(): Observable<Evenement[]> {
    return this.http.get<Evenement[]>(`${environment.apiUrl}/evenements`);
  }

  creerEvenement(corps: { titre: string; description: string; lieu: string; debut: string; fin: string; capacite: number }): Observable<Evenement> {
    return this.http.post<Evenement>(`${environment.apiUrl}/evenements`, corps);
  }

  publierEvenement(id: string): Observable<Evenement> {
    return this.http.post<Evenement>(`${environment.apiUrl}/evenements/${id}/publication`, {});
  }

  inscrireEvenement(id: string): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/evenements/${id}/inscriptions`, {});
  }

  cloturerEvenement(id: string): Observable<Evenement> {
    return this.http.post<Evenement>(`${environment.apiUrl}/evenements/${id}/cloture`, {});
  }

  /** A14 — calendrier iCal des événements publiés à venir. */
  icalEvenements(): Observable<string> {
    return this.http.get(`${environment.apiUrl}/evenements/ical`, { responseType: 'text' });
  }
}
