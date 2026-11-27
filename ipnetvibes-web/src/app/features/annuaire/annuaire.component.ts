import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { messageApi } from '../../core/message-api';
import { MessagerieService, Personne } from '../../core/messagerie.service';
import { AnnuaireVueComponent } from './annuaire-vue.component';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-annuaire',
  standalone: true,
  imports: [AnnuaireVueComponent],
  templateUrl: './annuaire.component.html'
})
export class AnnuaireComponent {
  private readonly annuaire = inject(MessagerieService);
  private readonly fb = inject(FormBuilder);

  readonly personne = signal<Personne | null>(null);
  readonly erreur = signal('');
  readonly cherche = signal(false);
  readonly form = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]]
  });

  chercher(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.erreur.set('');
    this.annuaire.chercher(this.form.getRawValue().email).subscribe({
      next: personne => {
        this.personne.set(personne);
        this.cherche.set(true);
      },
      error: erreur => {
        this.personne.set(null);
        this.cherche.set(true);
        this.erreur.set(messageApi(erreur));
      }
    });
  }
}
