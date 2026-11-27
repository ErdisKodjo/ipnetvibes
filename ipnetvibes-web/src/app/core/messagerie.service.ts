import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { SessionService } from './session.service';
import { SuiviService } from './suivi.service';

export interface Personne {
  publicId: string;
  nom: string;
  prenom: string;
  role: string;
}

export interface Conversation {
  publicId: string;
  type: string;
  titre: string | null;
  majLe: string;
}

export interface Message {
  publicId: string;
  auteurId: string;
  texte: string | null;
  nomFichier: string | null;
  envoyeLe: string;
  lu: boolean;
}

export interface Page<T> {
  contenu: T[];
  page: number;
  taille: number;
  total: number;
}

export interface Signal {
  type: string;
  conversationId: string;
  horodatage: string;
}

@Injectable({ providedIn: 'root' })
export class MessagerieService {
  private readonly http = inject(HttpClient);
  private readonly session = inject(SessionService);
  private readonly suivi = inject(SuiviService);

  chercher(email: string): Observable<Personne> {
    return this.http.get<Personne>(`${environment.apiUrl}/annuaire`, { params: { email } });
  }

  conversations(page = 0, size = 20): Observable<Page<Conversation>> {
    return this.http.get<Page<Conversation>>(`${environment.apiUrl}/conversations`, { params: { page, size } });
  }

  ouvrir(participantId: string): Observable<Conversation> {
    return this.http.post<Conversation>(`${environment.apiUrl}/conversations`, {
      type: 'PRIVEE',
      titre: null,
      participantIds: [participantId]
    });
  }

  ouvrirGroupe(titre: string, participantIds: string[]): Observable<Conversation> {
    return this.http.post<Conversation>(`${environment.apiUrl}/conversations`, {
      type: 'GROUPE',
      titre,
      participantIds
    });
  }

  signaler(messageId: string, motif: string): Observable<unknown> {
    return this.http.post(`${environment.apiUrl}/signalements`, {
      cibleType: 'MESSAGE',
      cibleId: messageId,
      motif
    });
  }

  messages(id: string): Observable<Page<Message>> {
    return this.http.get<Page<Message>>(`${environment.apiUrl}/conversations/${id}/messages`, {
      params: { page: 0, size: 50 }
    });
  }

  envoyer(id: string, texte: string, fichier: File | null): Observable<Message> {
    if (fichier) {
      const corps = new FormData();
      if (texte.trim().length > 0) {
        corps.append('texte', texte);
      }
      corps.append('fichier', fichier);
      return this.http.post<Message>(`${environment.apiUrl}/conversations/${id}/messages`, corps);
    }
    return this.http.post<Message>(`${environment.apiUrl}/conversations/${id}/messages`, { texte });
  }

  fichier(messageId: string): Observable<Blob> {
    return this.http.get(`${environment.apiUrl}/conversations/messages/${messageId}/fichier`, { responseType: 'blob' });
  }

  lire(id: string): Observable<unknown> {
    return this.http.post(`${environment.apiUrl}/conversations/${id}/lecture`, {});
  }

  saisie(id: string): Observable<unknown> {
    return this.http.post(`${environment.apiUrl}/conversations/${id}/saisie`, {});
  }

  saisies(id: string): Observable<{ utilisateurId: string }[]> {
    return this.http.get<{ utilisateurId: string }[]>(`${environment.apiUrl}/conversations/${id}/saisie`);
  }

  signaux(depuis: string): Observable<Signal[]> {
    return this.http.get<Signal[]>(`${environment.apiUrl}/conversations/temps-reel`, { params: { depuis } });
  }

  flux(depuis: () => string, arret: AbortSignal): Observable<Signal> {
    return new Observable(observateur => {
      const controle = new AbortController();
      const couper = () => controle.abort();
      arret.addEventListener('abort', couper);
      const jeton = this.session.lire()?.accessToken ?? '';
      const reference = this.suivi.lire();
      fetch(`${environment.apiUrl}/conversations/flux?depuis=${encodeURIComponent(depuis())}`, {
        headers: {
          Authorization: `Bearer ${jeton}`,
          Accept: 'text/event-stream',
          ...(reference ? { 'X-Correlation-Id': reference } : {})
        },
        signal: controle.signal
      }).then(async reponse => {
        this.suivi.retenir(reponse.headers.get('X-Correlation-Id'));
        if (!reponse.ok || !reponse.body) {
          observateur.error(new Error('flux'));
          return;
        }
        const lecteur = reponse.body.getReader();
        const decodeur = new TextDecoder();
        let tampon = '';
        for (;;) {
          const morceau = await lecteur.read();
          if (morceau.done) {
            break;
          }
          tampon += decodeur.decode(morceau.value, { stream: true });
          const blocs = tampon.split(/\n\n/);
          tampon = blocs.pop() ?? '';
          for (const bloc of blocs) {
            const data = bloc.split('\n')
              .filter(ligne => ligne.startsWith('data:'))
              .map(ligne => ligne.slice(5).trim())
              .join('');
            if (!data || data === '{}') {
              continue;
            }
            try {
              observateur.next(JSON.parse(data) as Signal);
            } catch {
              continue;
            }
          }
        }
        observateur.complete();
      }).catch(erreur => {
        if (!arret.aborted) {
          observateur.error(erreur);
        }
      });
      return () => {
        arret.removeEventListener('abort', couper);
        controle.abort();
      };
    });
  }
}
