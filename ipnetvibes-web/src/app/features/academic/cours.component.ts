import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { AdminService, Filiere } from '../../core/admin.service';
import { AcademicService, Cours } from '../../core/academic.service';
import { messageApi } from '../../core/message-api';
import { SessionService } from '../../core/session.service';
import { CoursVueComponent } from './cours-vue.component';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-cours',
  standalone: true,
  imports: [CoursVueComponent],
  templateUrl: './cours.component.html'
})
export class CoursComponent {
  private readonly academic = inject(AcademicService);
  private readonly admin = inject(AdminService);
  private readonly session = inject(SessionService);
  private readonly fb = inject(FormBuilder);

  readonly liste = signal<Cours[]>([]);
  readonly filieres = signal<Filiere[]>([]);
  readonly erreur = signal('');
  readonly message = signal('');
  readonly enseignant = this.session.lire()?.role === 'ENSEIGNANT' || this.session.lire()?.role === 'ADMINISTRATEUR';
  readonly form = this.fb.nonNullable.group({
    nom: ['', Validators.required],
    code: ['', Validators.required],
    filiereId: ['', Validators.required],
    annee: ['2026-2027', Validators.required]
  });

  constructor() {
    this.charger();
    if (this.enseignant) {
      this.admin.filieres().subscribe({
        next: filieres => this.filieres.set(filieres),
        error: erreur => this.erreur.set(messageApi(erreur))
      });
    }
  }

  creer(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const valeur = this.form.getRawValue();
    this.academic.creerCours(valeur.nom, valeur.code, valeur.filiereId, valeur.annee).subscribe({
      next: () => {
        this.form.reset({ nom: '', code: '', filiereId: '', annee: '2026-2027' });
        this.message.set('Cours créé.');
        this.charger();
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  private charger(): void {
    this.academic.cours().subscribe({
      next: cours => this.liste.set(cours),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }
}
