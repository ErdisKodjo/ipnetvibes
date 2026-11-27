import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface DocumentBibliotheque {
  publicId: string;
  titre: string;
  nomFichier: string;
}

export interface Enfant {
  publicId: string;
  nom: string;
  prenom: string;
  filiereId: string | null;
}

export interface Cours {
  publicId: string;
  nom: string;
  code: string;
  filiereId: string;
  annee: string;
}

export interface Ressource {
  publicId: string;
  titre: string;
  nomFichier: string;
}

export interface Chapitre {
  publicId: string;
  titre: string;
  ordre: number;
  ressources: Ressource[];
}

export interface CoursDetail extends Cours {
  chapitres: Chapitre[];
}

export interface Devoir {
  publicId: string;
  titre: string;
  consigne: string;
  dateLimite: string;
  bareme: number;
  autoriseRetard: boolean;
  statut: string;
  horodatage: string | null;
}

export interface Note {
  publicId: string;
  etudiantId: string;
  valeur: number;
  bareme: number;
  publiee: boolean;
  appreciation: string | null;
}

export interface Seance {
  publicId: string;
  salle: string;
  jour: string;
  heureDebut: string;
  heureFin: string;
}

export interface LigneAppel {
  publicId: string | null;
  etudiantId: string;
  nom: string;
  prenom: string;
  present: boolean;
  saisi: boolean;
  jour: string;
}

export interface MembreGroupe {
  publicId: string;
  nom: string;
  prenom: string;
}

export interface GroupeTravail {
  publicId: string;
  nom: string;
  membres: MembreGroupe[];
}

export interface QuestionForum {
  publicId: string;
  auteurId: string;
  nom: string;
  prenom: string;
  titre: string;
  texte: string;
  creeLe: string;
  reponses: number;
}

export interface ReponseForum {
  publicId: string;
  auteurId: string;
  nom: string;
  prenom: string;
  texte: string;
  creeLe: string;
}

export interface QuizResume {
  publicId: string;
  titre: string;
  tentativesMax: number;
  dureeMin: number;
}

export interface QuestionQuiz {
  position: number;
  type: string;
  enonce: string;
  bareme: number;
  propositions: {
    choix?: string[];
    gauches?: string[];
    droites?: string[];
  };
}

export interface QuizDetail extends QuizResume {
  questions: QuestionQuiz[];
}

@Injectable({ providedIn: 'root' })
export class AcademicService {
  private readonly http = inject(HttpClient);

  bibliotheque(filiereId: string): Observable<DocumentBibliotheque[]> {
    return this.http.get<DocumentBibliotheque[]>(`${environment.apiUrl}/filieres/${filiereId}/bibliotheque`);
  }

  deposerDocument(filiereId: string, titre: string, fichier: File): Observable<DocumentBibliotheque> {
    const corps = new FormData();
    corps.append('titre', titre);
    corps.append('fichier', fichier);
    return this.http.post<DocumentBibliotheque>(`${environment.apiUrl}/filieres/${filiereId}/bibliotheque`, corps);
  }

  telechargerDocument(piece: DocumentBibliotheque): void {
    this.http.get(`${environment.apiUrl}/bibliotheque/${piece.publicId}`, { responseType: 'blob' }).subscribe(blob => {
      const url = URL.createObjectURL(blob);
      const lien = document.createElement('a');
      lien.href = url;
      lien.download = piece.nomFichier;
      lien.click();
      URL.revokeObjectURL(url);
    });
  }

  enfants(): Observable<Enfant[]> {
    return this.http.get<Enfant[]>(`${environment.apiUrl}/enfants`);
  }

  cours(etudiantId?: string): Observable<Cours[]> {
    return this.http.get<Cours[]>(`${environment.apiUrl}/cours`, {
      params: etudiantId ? { etudiantId } : {}
    });
  }

  detail(id: string): Observable<CoursDetail> {
    return this.http.get<CoursDetail>(`${environment.apiUrl}/cours/${id}`);
  }

  devoirs(coursId: string): Observable<Devoir[]> {
    return this.http.get<Devoir[]>(`${environment.apiUrl}/cours/${coursId}/devoirs`);
  }

  deposer(devoirId: string, fichier: File): Observable<{ statut: string }> {
    const corps = new FormData();
    corps.append('fichier', fichier);
    return this.http.post<{ statut: string }>(`${environment.apiUrl}/devoirs/${devoirId}/rendus`, corps);
  }

  notes(coursId: string, etudiantId?: string): Observable<Note[]> {
    return this.http.get<Note[]>(`${environment.apiUrl}/cours/${coursId}/notes`, {
      params: etudiantId ? { etudiantId } : {}
    });
  }

  moyenne(coursId: string, etudiantId?: string): Observable<{ moyenne: number | null }> {
    return this.http.get<{ moyenne: number | null }>(`${environment.apiUrl}/cours/${coursId}/moyenne`, {
      params: etudiantId ? { etudiantId } : {}
    });
  }

  seances(filiereId: string): Observable<Seance[]> {
    return this.http.get<Seance[]>(`${environment.apiUrl}/filieres/${filiereId}/seances`);
  }

  quiz(coursId: string): Observable<QuizResume[]> {
    return this.http.get<QuizResume[]>(`${environment.apiUrl}/cours/${coursId}/quiz`);
  }

  consulterQuiz(id: string): Observable<QuizDetail> {
    return this.http.get<QuizDetail>(`${environment.apiUrl}/quiz/${id}`);
  }

  creerQuiz(coursId: string, corps: unknown): Observable<{ publicId: string; titre: string }> {
    return this.http.post<{ publicId: string; titre: string }>(`${environment.apiUrl}/cours/${coursId}/quiz`, corps);
  }

  soumettreQuiz(id: string, reponses: unknown[]): Observable<{ score: number; statut: string }> {
    return this.http.post<{ score: number; statut: string }>(`${environment.apiUrl}/quiz/${id}/tentatives`, { reponses });
  }

  creerCours(nom: string, code: string, filiereId: string, annee: string): Observable<Cours> {
    return this.http.post<Cours>(`${environment.apiUrl}/cours`, { nom, code, filiereId, annee });
  }

  chapitre(coursId: string, titre: string, ordre: number): Observable<unknown> {
    return this.http.post(`${environment.apiUrl}/cours/${coursId}/chapitres`, { titre, ordre });
  }

  ressource(chapitreId: string, titre: string, fichier: File): Observable<unknown> {
    const corps = new FormData();
    corps.append('titre', titre);
    corps.append('fichier', fichier);
    return this.http.post(`${environment.apiUrl}/chapitres/${chapitreId}/ressources`, corps);
  }

  groupesTravail(coursId: string): Observable<GroupeTravail[]> {
    return this.http.get<GroupeTravail[]>(`${environment.apiUrl}/cours/${coursId}/groupes-travail`);
  }

  forum(coursId: string): Observable<QuestionForum[]> {
    return this.http.get<QuestionForum[]>(`${environment.apiUrl}/cours/${coursId}/forum`);
  }

  poserQuestion(coursId: string, titre: string, texte: string): Observable<QuestionForum> {
    return this.http.post<QuestionForum>(`${environment.apiUrl}/cours/${coursId}/forum`, { titre, texte });
  }

  reponsesForum(questionId: string): Observable<ReponseForum[]> {
    return this.http.get<ReponseForum[]>(`${environment.apiUrl}/forum/${questionId}/reponses`);
  }

  repondreForum(questionId: string, texte: string): Observable<ReponseForum> {
    return this.http.post<ReponseForum>(`${environment.apiUrl}/forum/${questionId}/reponses`, { texte });
  }

  creerGroupeTravail(coursId: string, nom: string): Observable<GroupeTravail> {
    return this.http.post<GroupeTravail>(`${environment.apiUrl}/cours/${coursId}/groupes-travail`, { nom });
  }

  ajouterMembre(groupeId: string, etudiantId: string): Observable<GroupeTravail> {
    return this.http.post<GroupeTravail>(`${environment.apiUrl}/groupes-travail/${groupeId}/membres`, { etudiantId });
  }

  retirerMembre(groupeId: string, etudiantId: string): Observable<GroupeTravail> {
    return this.http.delete<GroupeTravail>(`${environment.apiUrl}/groupes-travail/${groupeId}/membres/${etudiantId}`);
  }

  creerDevoir(coursId: string, corps: { titre: string; consigne: string; dateLimite: string; bareme: number; autoriseRetard: boolean }): Observable<unknown> {
    return this.http.post(`${environment.apiUrl}/cours/${coursId}/devoirs`, corps);
  }

  inscrire(coursId: string, etudiantId: string): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/cours/${coursId}/inscriptions`, { etudiantId });
  }

  saisirNote(coursId: string, corps: { etudiantId: string; valeur: number; bareme: number; appreciation: string | null }): Observable<Note> {
    return this.http.post<Note>(`${environment.apiUrl}/cours/${coursId}/notes`, corps);
  }

  publierNote(id: string): Observable<Note> {
    return this.http.post<Note>(`${environment.apiUrl}/notes/${id}/publication`, {});
  }

  planifier(corps: { filiereId: string; coursId: string; salle: string; jour: string; heureDebut: string; heureFin: string }): Observable<Seance> {
    return this.http.post<Seance>(`${environment.apiUrl}/seances`, corps);
  }

  appel(seanceId: string, jour: string): Observable<LigneAppel[]> {
    return this.http.get<LigneAppel[]>(`${environment.apiUrl}/seances/${seanceId}/appel`, { params: { jour } });
  }

  enregistrerAppel(seanceId: string, jour: string, lignes: { etudiantId: string; present: boolean }[]): Observable<LigneAppel[]> {
    return this.http.put<LigneAppel[]>(`${environment.apiUrl}/seances/${seanceId}/appel`, { jour, lignes });
  }

  ical(filiereId: string): Observable<string> {
    return this.http.get(`${environment.apiUrl}/filieres/${filiereId}/seances/ical`, { responseType: 'text' });
  }

  telecharger(ressource: Ressource): void {
    this.http.get(`${environment.apiUrl}/ressources/${ressource.publicId}`, { responseType: 'blob' }).subscribe(blob => {
      const url = URL.createObjectURL(blob);
      const lien = document.createElement('a');
      lien.href = url;
      lien.download = ressource.nomFichier;
      lien.click();
      URL.revokeObjectURL(url);
    });
  }
}
