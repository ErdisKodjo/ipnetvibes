import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { AcademicService, Cours, Enfant, LigneAppel, Seance } from '../../core/academic.service';
import { messageApi } from '../../core/message-api';
import { SessionService } from '../../core/session.service';
import { EmploiVueComponent } from './emploi-vue.component';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-emploi',
  standalone: true,
  imports: [EmploiVueComponent],
  templateUrl: './emploi.component.html'
})
export class EmploiComponent {
  private readonly academic = inject(AcademicService);
  private readonly session = inject(SessionService);
  private readonly fb = inject(FormBuilder);

  readonly seances = signal<Seance[]>([]);
  readonly cours = signal<Cours[]>([]);
  readonly appel = signal<string | null>(null);
  readonly lignes = signal<LigneAppel[]>([]);
  readonly jourAppel = signal(new Date().toISOString().slice(0, 10));
  readonly erreur = signal('');
  readonly message = signal('');
  readonly enseignant = this.session.lire()?.role === 'ENSEIGNANT' || this.session.lire()?.role === 'ADMINISTRATEUR';
  readonly parent = this.session.lire()?.role === 'PARENT';
  readonly enfants = signal<Enfant[]>([]);
  readonly enfantId = signal('');
  filiereId = '';
  readonly form = this.fb.nonNullable.group({
    coursId: ['', Validators.required],
    salle: ['', Validators.required],
    jour: ['LUNDI', Validators.required],
    heureDebut: ['08:00', Validators.required],
    heureFin: ['10:00', Validators.required]
  });

  constructor() {
    if (this.parent) {
      this.academic.enfants().subscribe({
        next: enfants => {
          this.enfants.set(enfants);
          if (enfants.length > 0) {
            this.choisirEnfant(enfants[0].publicId);
          }
        },
        error: erreur => this.erreur.set(messageApi(erreur))
      });
      return;
    }
    this.session.profil().subscribe({
      next: profil => {
        if (this.enseignant) {
          this.academic.cours().subscribe({
            next: cours => {
              this.cours.set(cours);
              if (cours.length > 0) {
                this.form.controls.coursId.setValue(cours[0].publicId);
                this.afficher(cours[0].filiereId);
              }
            },
            error: erreur => this.erreur.set(messageApi(erreur))
          });
          return;
        }
        if (!profil.filiereId) {
          this.erreur.set('Ce compte n\'est rattaché à aucune filière.');
          return;
        }
        this.afficher(profil.filiereId);
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  choisirEnfant(etudiantId: string): void {
    this.enfantId.set(etudiantId);
    const enfant = this.enfants().find(item => item.publicId === etudiantId);
    if (!enfant?.filiereId) {
      this.seances.set([]);
      this.filiereId = '';
      this.erreur.set('Cet étudiant n\'est rattaché à aucune filière.');
      return;
    }
    this.erreur.set('');
    this.afficher(enfant.filiereId);
  }

  changerCours(): void {
    const choisi = this.cours().find(item => item.publicId === this.form.getRawValue().coursId);
    if (choisi) {
      this.afficher(choisi.filiereId);
    }
  }

  planifier(): void {
    if (this.form.invalid || !this.filiereId) {
      this.form.markAllAsTouched();
      return;
    }
    const valeur = this.form.getRawValue();
    this.academic.planifier({
      filiereId: this.filiereId,
      coursId: valeur.coursId,
      salle: valeur.salle,
      jour: valeur.jour,
      heureDebut: this.heure(valeur.heureDebut),
      heureFin: this.heure(valeur.heureFin)
    }).subscribe({
      next: () => {
        this.message.set('Séance planifiée.');
        this.afficher(this.filiereId);
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  ouvrirAppel(seance: Seance): void {
    this.erreur.set('');
    if (this.appel() === seance.publicId) {
      this.appel.set(null);
      return;
    }
    this.appel.set(seance.publicId);
    this.chargerAppel();
  }

  choisirJour(evenement: Event): void {
    const valeur = (evenement.target as HTMLInputElement).value;
    if (!valeur) {
      return;
    }
    this.jourAppel.set(valeur);
    this.chargerAppel();
  }

  cocher(ligne: LigneAppel, evenement: Event): void {
    const present = (evenement.target as HTMLInputElement).checked;
    this.lignes.update(liste => liste.map(item => item.etudiantId === ligne.etudiantId ? { ...item, present } : item));
  }

  enregistrerAppel(): void {
    const seanceId = this.appel();
    if (!seanceId) {
      return;
    }
    const lignes = this.lignes().map(ligne => ({ etudiantId: ligne.etudiantId, present: ligne.present }));
    this.academic.enregistrerAppel(seanceId, this.jourAppel(), lignes).subscribe({
      next: resultat => {
        this.lignes.set(resultat);
        this.message.set('Appel enregistré.');
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  telecharger(): void {
    if (!this.filiereId) {
      return;
    }
    this.academic.ical(this.filiereId).subscribe({
      next: contenu => {
        const lien = document.createElement('a');
        lien.href = URL.createObjectURL(new Blob([contenu], { type: 'text/calendar' }));
        lien.download = 'emploi.ics';
        lien.click();
        URL.revokeObjectURL(lien.href);
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  private chargerAppel(): void {
    const seanceId = this.appel();
    if (!seanceId) {
      return;
    }
    this.academic.appel(seanceId, this.jourAppel()).subscribe({
      next: lignes => this.lignes.set(lignes),
      error: erreur => {
        this.lignes.set([]);
        this.erreur.set(messageApi(erreur));
      }
    });
  }

  private afficher(filiereId: string): void {
    this.filiereId = filiereId;
    this.academic.seances(filiereId).subscribe({
      next: seances => this.seances.set(seances),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  private heure(valeur: string): string {
    return valeur.length === 5 ? `${valeur}:00` : valeur;
  }
}
