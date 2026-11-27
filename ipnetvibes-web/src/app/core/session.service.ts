import { Injectable, inject } from '@angular/core';
import { SuiviService } from './suivi.service';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';

export interface Session {
  accessToken: string;
  refreshToken: string;
  expiresIn: number;
  role: string;
}

export interface Profil {
  publicId: string;
  email: string;
  nom: string;
  prenom: string;
  role: string;
  filiereId: string | null;
}

const CLE = 'ipnet.session';

@Injectable({ providedIn: 'root' })
export class SessionService {
  private readonly http = inject(HttpClient);
  private readonly suivi = inject(SuiviService);

  lire(): Session | null {
    const brut = sessionStorage.getItem(CLE);
    return brut ? JSON.parse(brut) as Session : null;
  }

  connecter(email: string, motDePasse: string): Observable<Session> {
    return this.http.post<Session>(`${environment.apiUrl}/auth/connexion`, { email, motDePasse }).pipe(
      tap(session => this.memoriser(session))
    );
  }

  inscrire(token: string, motDePasse: string, nom: string, prenom: string): Observable<Session> {
    return this.http.post<Session>(`${environment.apiUrl}/auth/inscription`, { token, motDePasse, nom, prenom }).pipe(
      tap(session => this.memoriser(session))
    );
  }

  demanderReinitialisation(email: string): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/auth/mot-de-passe/oublie`, { email });
  }

  reinitialiser(token: string, motDePasse: string): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/auth/mot-de-passe/reinitialiser`, { token, motDePasse });
  }

  rafraichir(): Observable<Session> {
    const actuel = this.lire();
    return this.http.post<Session>(`${environment.apiUrl}/auth/refresh`, { refreshToken: actuel?.refreshToken }).pipe(
      tap(session => this.memoriser(session))
    );
  }

  deconnecter(): Observable<void> {
    const actuel = this.lire();
    return this.http.post<void>(`${environment.apiUrl}/auth/deconnexion`, { refreshToken: actuel?.refreshToken }).pipe(
      tap(() => sessionStorage.removeItem(CLE))
    );
  }

  oublier(): void {
    sessionStorage.removeItem(CLE);
    this.suivi.oublier();
  }

  profil(): Observable<Profil> {
    return this.http.get<Profil>(`${environment.apiUrl}/moi`);
  }

  enregistrerProfil(nom: string, prenom: string): Observable<Profil> {
    return this.http.put<Profil>(`${environment.apiUrl}/moi`, { nom, prenom });
  }

  exporterDonnees(): Observable<Blob> {
    return this.http.get(`${environment.apiUrl}/moi/export`, { responseType: 'blob' });
  }

  retirerCompte(motDePasse: string): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/moi/retrait`, { motDePasse });
  }

  private memoriser(session: Session): void {
    sessionStorage.setItem(CLE, JSON.stringify(session));
  }
}
