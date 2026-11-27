import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { forkJoin } from 'rxjs';
import { AcademicService, Enfant } from '../../core/academic.service';
import { messageApi } from '../../core/message-api';
import { SessionService } from '../../core/session.service';
import { BulletinVueComponent, LigneBulletin } from './bulletin-vue.component';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-bulletin',
  standalone: true,
  imports: [BulletinVueComponent],
  templateUrl: './bulletin.component.html'
})
export class BulletinComponent {
  private readonly academic = inject(AcademicService);
  private readonly session = inject(SessionService);

  readonly etudiant = this.session.lire()?.role === 'ETUDIANT';
  readonly parent = this.session.lire()?.role === 'PARENT';
  readonly enfants = signal<Enfant[]>([]);
  readonly enfantId = signal('');
  readonly lignes = signal<LigneBulletin[]>([]);
  readonly erreur = signal('');

  constructor() {
    if (this.parent) {
      this.academic.enfants().subscribe({
        next: enfants => {
          this.enfants.set(enfants);
          if (enfants.length > 0) {
            this.choisir(enfants[0].publicId);
          }
        },
        error: erreur => this.erreur.set(messageApi(erreur))
      });
      return;
    }
    if (this.etudiant) {
      this.charger();
    }
  }

  choisir(etudiantId: string): void {
    this.enfantId.set(etudiantId);
    this.charger(etudiantId);
  }

  private charger(etudiantId?: string): void {
    this.academic.cours(etudiantId).subscribe({
      next: cours => {
        if (cours.length === 0) {
          this.lignes.set([]);
          return;
        }
        forkJoin(cours.map(item => forkJoin({
          notes: this.academic.notes(item.publicId, etudiantId),
          moyenne: this.academic.moyenne(item.publicId, etudiantId)
        }))).subscribe({
          next: resultats => this.lignes.set(resultats.map((resultat, index) => ({
            cours: cours[index].nom,
            code: cours[index].code,
            moyenne: resultat.moyenne.moyenne,
            notes: resultat.notes
          }))),
          error: erreur => this.erreur.set(messageApi(erreur))
        });
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  imprimer(): void {
    window.print();
  }
}
