import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { SessionService } from './session.service';
import { SuiviService } from './suivi.service';

export interface Notification {
  publicId: string;
  type: string;
  titre: string;
  corps: string;
  lue: boolean;
  creeLe: string;
}

export interface PageNotifications {
  contenu: Notification[];
  page: number;
  taille: number;
  total: number;
}

export interface Preferences {
  email: boolean;
  push: boolean;
  digest: boolean;
}

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private readonly http = inject(HttpClient);
  private readonly session = inject(SessionService);
  private readonly suivi = inject(SuiviService);
  readonly nonLues = signal(0);
  readonly arrivee = signal(0);
  readonly canal = signal<'direct' | 'repli'>('direct');

  lister(page = 0, size = 20): Observable<PageNotifications> {
    return this.http.get<PageNotifications>(`${environment.apiUrl}/notifications`, { params: { page, size } }).pipe(
      tap(resultat => {
        if (page === 0) {
          this.nonLues.set(resultat.contenu.filter(notification => !notification.lue).length);
        }
      })
    );
  }

  lire(id: string): Observable<Notification> {
    return this.http.post<Notification>(`${environment.apiUrl}/notifications/${id}/lecture`, {}).pipe(
      tap(() => this.nonLues.update(nombre => Math.max(0, nombre - 1)))
    );
  }

  preferences(): Observable<Preferences> {
    return this.http.get<Preferences>(`${environment.apiUrl}/notifications/preferences`);
  }

  enregistrer(preferences: Preferences): Observable<Preferences> {
    return this.http.put<Preferences>(`${environment.apiUrl}/notifications/preferences`, preferences);
  }

  tempsReel(depuis: string): Observable<Notification[]> {
    return this.http.get<Notification[]>(`${environment.apiUrl}/notifications/temps-reel`, { params: { depuis } });
  }

  flux(depuis: () => string, arret: AbortSignal): Observable<Notification> {
    return new Observable(observateur => {
      const controle = new AbortController();
      const couper = () => controle.abort();
      arret.addEventListener('abort', couper);
      const jeton = this.session.lire()?.accessToken ?? '';
      const reference = this.suivi.lire();
      fetch(`${environment.apiUrl}/notifications/flux?depuis=${encodeURIComponent(depuis())}`, {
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
              observateur.next(JSON.parse(data) as Notification);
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
