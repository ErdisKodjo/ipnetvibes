import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

/** A2 — un résultat de recherche global, groupé par nature. */
export interface ResultatRecherche {
  publications: { publicId: string; auteurId: string; texte: string; visibilite: string }[];
  clubs: { publicId: string; nom: string; membre: boolean }[];
  evenements: { publicId: string; titre: string; lieu: string; debut: string }[];
  forum: { publicId: string; coursId: string; titre: string; texte: string }[];
}

/** A2 — recherche globale du campus, filtrée par les cercles du membre. */
@Injectable({ providedIn: 'root' })
export class RechercheService {
  private readonly http = inject(HttpClient);

  chercher(terme: string): Observable<ResultatRecherche> {
    return this.http.get<ResultatRecherche>(`${environment.apiUrl}/recherche`, {
      params: { q: terme }
    });
  }
}
