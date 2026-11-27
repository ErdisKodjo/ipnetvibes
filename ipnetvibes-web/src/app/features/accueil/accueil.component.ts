import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { AdminService, Annonce } from '../../core/admin.service';
import { Badge, BadgeService } from '../../core/badge.service';
import { MessagerieService } from '../../core/messagerie.service';
import { Profil, SessionService } from '../../core/session.service';
import { messageApi } from '../../core/message-api';
import { AccueilVueComponent } from './accueil-vue.component';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-accueil',
  standalone: true,
  imports: [AccueilVueComponent],
  templateUrl: './accueil.component.html'
})
export class AccueilComponent {
  private readonly session = inject(SessionService);
  private readonly admin = inject(AdminService);
  private readonly badgesApi = inject(BadgeService);
  private readonly annuaire = inject(MessagerieService);
  private readonly fb = inject(FormBuilder);

  readonly profil = signal<Profil | null>(null);
  readonly annonces = signal<Annonce[]>([]);
  readonly miens = signal<Badge[]>([]);
  readonly catalogue = signal<Badge[]>([]);
  readonly erreur = signal('');
  readonly message = signal('');
  readonly attribution = this.rolePeutDecerner();
  readonly creation = this.fb.nonNullable.group({
    nom: ['', Validators.required],
    description: ['', Validators.required]
  });
  readonly remise = this.fb.nonNullable.group({
    badgeId: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]]
  });

  constructor() {
    this.session.profil().subscribe({
      next: profil => this.profil.set(profil),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
    this.badgesApi.miens().subscribe({
      next: liste => this.miens.set(liste),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
    if (this.attribution) {
      this.chargerCatalogue();
    }
    this.admin.annonces().subscribe({
      next: liste => this.annonces.set(liste),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  creer(): void {
    if (this.creation.invalid) {
      this.creation.markAllAsTouched();
      return;
    }
    const valeur = this.creation.getRawValue();
    this.badgesApi.creer(valeur.nom, valeur.description).subscribe({
      next: () => {
        this.creation.reset({ nom: '', description: '' });
        this.message.set('Badge créé.');
        this.chargerCatalogue();
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  attribuer(): void {
    if (this.remise.invalid) {
      this.remise.markAllAsTouched();
      return;
    }
    const valeur = this.remise.getRawValue();
    this.annuaire.chercher(valeur.email).subscribe({
      next: personne => this.badgesApi.attribuer(valeur.badgeId, personne.publicId).subscribe({
        next: () => {
          this.remise.patchValue({ email: '' });
          this.message.set('Badge décerné.');
        },
        error: erreur => this.erreur.set(messageApi(erreur))
      }),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  private chargerCatalogue(): void {
    this.badgesApi.catalogue().subscribe({
      next: liste => {
        this.catalogue.set(liste);
        if (!this.remise.controls.badgeId.value && liste.length > 0) {
          this.remise.controls.badgeId.setValue(liste[0].publicId);
        }
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  private rolePeutDecerner(): boolean {
    const role = this.session.lire()?.role;
    return role === 'ENSEIGNANT' || role === 'ADMINISTRATIF' || role === 'ADMINISTRATEUR';
  }
}
