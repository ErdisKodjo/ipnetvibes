import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface Annonce {
  publicId: string;
  titre: string;
  message: string;
  prioritaire: boolean;
  creeLe: string;
}

export interface Filiere {
  publicId: string;
  nom: string;
  niveau: string;
}

export interface LigneImport {
  ligne: number;
  email: string;
  statut: string;
  detail: string;
}

export interface RapportImport {
  lignes: LigneImport[];
  reussites: number;
  erreurs: number;
}

export interface Signalement {
  publicId: string;
  rapporteurId: string | null;
  cibleType: string;
  cibleId: string;
  motif: string;
  statut: string;
  creeLe: string;
}

export interface Audit {
  acteurId: string;
  action: string;
  entite: string;
  reference: string;
  ip: string;
  dateAction: string;
}

export interface PageAudit {
  contenu: Audit[];
  page: number;
  taille: number;
  total: number;
}

export interface Tableau {
  comptes: number;
  comptesActifs: number;
  comptesSuspendus: number;
  filieres: number;
  cours: number;
  publications: number;
  signalementsOuverts: number;
  evenementsPublies: number;
  conversations: number;
  annonces: number;
}

@Injectable({ providedIn: 'root' })
export class AdminService {
  private readonly http = inject(HttpClient);

  annonces(): Observable<Annonce[]> {
    return this.http.get<Annonce[]>(`${environment.apiUrl}/annonces`);
  }

  publierAnnonce(corps: {
    titre: string;
    message: string;
    prioritaire: boolean;
    role: string | null;
    filiereId: string | null;
    groupeId: string | null;
  }): Observable<Annonce> {
    return this.http.post<Annonce>(`${environment.apiUrl}/annonces`, corps);
  }

  filieres(): Observable<Filiere[]> {
    return this.http.get<Filiere[]>(`${environment.apiUrl}/filieres`);
  }

  creerFiliere(nom: string, niveau: string): Observable<Filiere> {
    return this.http.post<Filiere>(`${environment.apiUrl}/filieres`, { nom, niveau });
  }

  creerGroupe(nom: string, filiereId: string): Observable<unknown> {
    return this.http.post(`${environment.apiUrl}/groupes`, { nom, filiereId });
  }

  importer(fichier: File): Observable<RapportImport> {
    const corps = new FormData();
    corps.append('fichier', fichier);
    return this.http.post<RapportImport>(`${environment.apiUrl}/imports/comptes`, corps);
  }

  suspendre(id: string): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/comptes/${id}/suspension`, {});
  }

  /** A9 — anonymisation d'un compte par l'administrateur (définitive). */
  anonymiser(id: string): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/comptes/${id}/anonymisation`, {});
  }

  activer(id: string): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/comptes/${id}/activation`, {});
  }

  signalements(): Observable<Signalement[]> {
    return this.http.get<Signalement[]>(`${environment.apiUrl}/signalements`);
  }

  prendre(id: string): Observable<Signalement> {
    return this.http.post<Signalement>(`${environment.apiUrl}/signalements/${id}/prise-en-charge`, {});
  }

  sanctionner(id: string, type: string, dureeHeures: number | null): Observable<unknown> {
    return this.http.post(`${environment.apiUrl}/signalements/${id}/sanctions`, { type, dureeHeures });
  }

  audit(page = 0, size = 20): Observable<PageAudit> {
    return this.http.get<PageAudit>(`${environment.apiUrl}/audit`, { params: { page, size } });
  }

  inviter(email: string, role: string, filiereId: string | null): Observable<{ token: string; message: string }> {
    return this.http.post<{ token: string; message: string }>(`${environment.apiUrl}/auth/invitations`, {
      email,
      role,
      filiereId,
      groupeId: null
    });
  }

  lierParent(parentId: string, etudiantId: string): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/liens-parent`, { parentId, etudiantId });
  }

  tableau(): Observable<Tableau> {
    return this.http.get<Tableau>(`${environment.apiUrl}/tableau`);
  }
}
