import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { Profil, SessionService } from '../../core/session.service';
import { messageApi } from '../../core/message-api';
import { ProfilVueComponent } from './profil-vue.component';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-profil',
  standalone: true,
  imports: [ProfilVueComponent],
  templateUrl: './profil.component.html'
})
export class ProfilComponent {
  private readonly session = inject(SessionService);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);

  readonly profil = signal<Profil | null>(null);
  readonly erreur = signal('');
  readonly message = signal('');
  readonly form = this.fb.nonNullable.group({
    nom: ['', Validators.required],
    prenom: ['', Validators.required]
  });
  readonly retrait = this.fb.nonNullable.group({
    motDePasse: ['', Validators.required]
  });

  constructor() {
    this.session.profil().subscribe({
      next: profil => {
        this.profil.set(profil);
        this.form.setValue({ nom: profil.nom, prenom: profil.prenom });
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  enregistrer(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const valeur = this.form.getRawValue();
    this.session.enregistrerProfil(valeur.nom, valeur.prenom).subscribe({
      next: profil => {
        this.profil.set(profil);
        this.message.set('Profil enregistré.');
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  retirer(): void {
    if (this.retrait.invalid) {
      this.retrait.markAllAsTouched();
      return;
    }
    this.session.retirerCompte(this.retrait.getRawValue().motDePasse).subscribe({
      next: () => {
        this.session.oublier();
        this.router.navigateByUrl('/connexion');
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  exporter(): void {
    this.session.exporterDonnees().subscribe({
      next: blob => {
        const lien = document.createElement('a');
        lien.href = URL.createObjectURL(blob);
        lien.download = 'ipnetvibes-donnees.json';
        lien.click();
        URL.revokeObjectURL(lien.href);
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }
}
