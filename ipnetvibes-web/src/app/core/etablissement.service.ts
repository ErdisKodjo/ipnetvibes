import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';

export interface Etablissement {
  publicId: string;
  nom: string;
  fuseau: string;
  annee: string;
}

@Injectable({ providedIn: 'root' })
export class EtablissementService {
  private readonly http = inject(HttpClient);
  readonly nom = signal('IPNET');
  readonly fuseau = signal('Europe/Paris');
  readonly annee = signal('2026-2027');

  charger(): Observable<Etablissement> {
    return this.http.get<Etablissement>(`${environment.apiUrl}/etablissement`).pipe(
      tap(etablissement => this.memoriser(etablissement))
    );
  }

  enregistrer(nom: string, fuseau: string, annee: string): Observable<Etablissement> {
    return this.http.put<Etablissement>(`${environment.apiUrl}/etablissement`, { nom, fuseau, annee }).pipe(
      tap(etablissement => this.memoriser(etablissement))
    );
  }

  private memoriser(etablissement: Etablissement): void {
    this.nom.set(etablissement.nom);
    this.fuseau.set(etablissement.fuseau);
    this.annee.set(etablissement.annee);
  }
}
