import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Club, PublicationClub, SocialService } from '../../core/social.service';
import { MessagerieService } from '../../core/messagerie.service';
import { messageApi } from '../../core/message-api';
import { ClubsVueComponent } from './clubs-vue.component';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-clubs',
  standalone: true,
  imports: [ClubsVueComponent],
  templateUrl: './clubs.component.html'
})
export class ClubsComponent {
  private readonly social = inject(SocialService);
  private readonly annuaire = inject(MessagerieService);
  private readonly fb = inject(FormBuilder);

  readonly clubs = signal<Club[]>([]);
  readonly publications = signal<Record<string, PublicationClub[]>>({});
  readonly ouvert = signal<string | null>(null);
  readonly erreur = signal('');
  readonly message = signal('');
  readonly creation = this.fb.nonNullable.group({
    nom: ['', Validators.required],
    prive: [false]
  });
  readonly messageClub = this.fb.nonNullable.group({
    texte: ['', Validators.required]
  });

  constructor() {
    this.charger();
  }

  creer(): void {
    if (this.creation.invalid) {
      this.creation.markAllAsTouched();
      return;
    }
    const valeur = this.creation.getRawValue();
    this.social.creerClub(valeur.nom, valeur.prive).subscribe({
      next: () => {
        this.creation.reset({ nom: '', prive: false });
        this.message.set('Club créé.');
        this.charger();
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  ouvrir(club: Club): void {
    if (this.ouvert() === club.publicId) {
      this.ouvert.set(null);
      return;
    }
    this.social.publicationsClub(club.publicId).subscribe({
      next: liste => {
        this.publications.update(actuel => ({ ...actuel, [club.publicId]: liste }));
        this.ouvert.set(club.publicId);
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  adherer(club: Club): void {
    this.social.adhererClub(club.publicId).subscribe({
      next: jour => this.remplacer(jour),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  quitter(club: Club): void {
    this.social.quitterClub(club.publicId).subscribe({
      next: jour => {
        this.remplacer(jour);
        this.message.set('Vous avez quitté le club.');
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  inviter(club: Club, email: string): void {
    const adresse = email.trim();
    if (!adresse) {
      return;
    }
    this.annuaire.chercher(adresse).subscribe({
      next: personne => this.social.inviterClub(club.publicId, personne.publicId).subscribe({
        next: jour => {
          this.remplacer(jour);
          this.message.set('Invitation enregistrée.');
        },
        error: erreur => this.erreur.set(messageApi(erreur))
      }),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  publier(club: Club): void {
    if (this.messageClub.invalid) {
      this.messageClub.markAllAsTouched();
      return;
    }
    this.social.publierClub(club.publicId, this.messageClub.getRawValue().texte).subscribe({
      next: () => {
        this.messageClub.reset({ texte: '' });
        this.social.publicationsClub(club.publicId).subscribe({
          next: liste => this.publications.update(actuel => ({ ...actuel, [club.publicId]: liste }))
        });
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  private remplacer(club: Club): void {
    this.clubs.update(liste => {
      const sans = liste.filter(item => item.publicId !== club.publicId);
      return club.prive && !club.membre ? sans : [...sans, club].sort((a, b) => a.nom.localeCompare(b.nom, 'fr'));
    });
  }

  private charger(): void {
    this.social.clubs().subscribe({
      next: clubs => this.clubs.set(clubs),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }
}
