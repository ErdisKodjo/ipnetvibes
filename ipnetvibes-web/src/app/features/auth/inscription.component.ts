import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { SessionService } from '../../core/session.service';
import { messageApi } from '../../core/message-api';
import { InscriptionVueComponent } from './inscription-vue.component';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-inscription',
  standalone: true,
  imports: [InscriptionVueComponent],
  templateUrl: './inscription.component.html'
})
export class InscriptionComponent {
  private readonly fb = inject(FormBuilder);
  private readonly session = inject(SessionService);
  private readonly router = inject(Router);

  readonly erreur = signal('');
  readonly enCours = signal(false);
  readonly form = this.fb.nonNullable.group({
    token: ['', Validators.required],
    nom: ['', Validators.required],
    prenom: ['', Validators.required],
    motDePasse: ['', [Validators.required, Validators.minLength(8)]]
  });

  soumettre(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.enCours.set(true);
    this.erreur.set('');
    const valeur = this.form.getRawValue();
    this.session.inscrire(valeur.token, valeur.motDePasse, valeur.nom, valeur.prenom).subscribe({
      next: () => this.router.navigateByUrl('/accueil'),
      error: erreur => {
        this.erreur.set(messageApi(erreur));
        this.enCours.set(false);
      }
    });
  }
}
