import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { SessionService } from '../../core/session.service';
import { messageApi } from '../../core/message-api';
import { MotDePasseVueComponent } from './mot-de-passe-vue.component';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-mot-de-passe',
  standalone: true,
  imports: [MotDePasseVueComponent],
  templateUrl: './mot-de-passe.component.html'
})
export class MotDePasseComponent {
  private readonly fb = inject(FormBuilder);
  private readonly session = inject(SessionService);

  readonly message = signal('');
  readonly erreur = signal('');
  readonly enCours = signal(false);
  readonly demande = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]]
  });
  readonly reset = this.fb.nonNullable.group({
    token: ['', Validators.required],
    motDePasse: ['', [Validators.required, Validators.minLength(8)]]
  });

  demander(): void {
    if (this.demande.invalid) {
      this.demande.markAllAsTouched();
      return;
    }
    this.enCours.set(true);
    this.erreur.set('');
    this.message.set('');
    this.session.demanderReinitialisation(this.demande.getRawValue().email).subscribe({
      next: () => {
        this.message.set('Si ce compte existe, un jeton vient d\'être envoyé.');
        this.enCours.set(false);
      },
      error: erreur => {
        this.erreur.set(messageApi(erreur));
        this.enCours.set(false);
      }
    });
  }

  reinitialiser(): void {
    if (this.reset.invalid) {
      this.reset.markAllAsTouched();
      return;
    }
    this.enCours.set(true);
    this.erreur.set('');
    this.message.set('');
    const valeur = this.reset.getRawValue();
    this.session.reinitialiser(valeur.token, valeur.motDePasse).subscribe({
      next: () => {
        this.message.set('Mot de passe mis à jour. Vous pouvez vous connecter.');
        this.enCours.set(false);
      },
      error: erreur => {
        this.erreur.set(messageApi(erreur));
        this.enCours.set(false);
      }
    });
  }
}
