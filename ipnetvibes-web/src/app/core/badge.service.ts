import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface Badge {
  publicId: string;
  nom: string;
  description: string;
}

@Injectable({ providedIn: 'root' })
export class BadgeService {
  private readonly http = inject(HttpClient);

  catalogue(): Observable<Badge[]> {
    return this.http.get<Badge[]>(`${environment.apiUrl}/badges`);
  }

  miens(): Observable<Badge[]> {
    return this.http.get<Badge[]>(`${environment.apiUrl}/badges/moi`);
  }

  creer(nom: string, description: string): Observable<Badge> {
    return this.http.post<Badge>(`${environment.apiUrl}/badges`, { nom, description });
  }

  attribuer(badgeId: string, etudiantId: string): Observable<Badge> {
    return this.http.post<Badge>(`${environment.apiUrl}/badges/${badgeId}/attributions`, { etudiantId });
  }
}
