import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Evenement, SocialService } from '../../core/social.service';
import { messageApi } from '../../core/message-api';
import { EvenementsVueComponent } from './evenements-vue.component';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-evenements',
  standalone: true,
  imports: [EvenementsVueComponent],
  templateUrl: './evenements.component.html'
})
export class EvenementsComponent {
  private readonly social = inject(SocialService);
  private readonly fb = inject(FormBuilder);

  readonly liste = signal<Evenement[]>([]);
  readonly erreur = signal('');
  readonly form = this.fb.nonNullable.group({
    titre: ['', Validators.required],
    description: ['', Validators.required],
    lieu: ['', Validators.required],
    debut: ['', Validators.required],
    fin: ['', Validators.required],
    capacite: [20, [Validators.required, Validators.min(1)]]
  });

  constructor() {
    this.charger();
  }

  creer(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const valeur = this.form.getRawValue();
    this.social.creerEvenement({
      titre: valeur.titre,
      description: valeur.description,
      lieu: valeur.lieu,
      debut: new Date(valeur.debut).toISOString(),
      fin: new Date(valeur.fin).toISOString(),
      capacite: valeur.capacite
    }).subscribe({
      next: () => {
        this.form.reset({ titre: '', description: '', lieu: '', debut: '', fin: '', capacite: 20 });
        this.charger();
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  publier(evenement: Evenement): void {
    this.social.publierEvenement(evenement.publicId).subscribe({
      next: () => this.charger(),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  inscrire(evenement: Evenement): void {
    this.social.inscrireEvenement(evenement.publicId).subscribe({
      next: () => this.erreur.set(''),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  cloturer(evenement: Evenement): void {
    this.social.cloturerEvenement(evenement.publicId).subscribe({
      next: () => this.charger(),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  /** A14 — télécharge le calendrier iCal des événements publiés à venir. */
  telechargerIcal(): void {
    this.social.icalEvenements().subscribe({
      next: contenu => {
        const lien = document.createElement('a');
        lien.href = URL.createObjectURL(new Blob([contenu], { type: 'text/calendar' }));
        lien.download = 'evenements.ics';
        lien.click();
        URL.revokeObjectURL(lien.href);
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  private charger(): void {
    this.social.evenements().subscribe({
      next: liste => this.liste.set(liste),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }
}
