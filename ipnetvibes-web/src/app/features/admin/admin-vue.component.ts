import { DateCampusPipe } from '../../core/date-campus.pipe';
import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { FormGroup, FormsModule, ReactiveFormsModule } from '@angular/forms';
import { Audit, Filiere, RapportImport, Signalement } from '../../core/admin.service';
import { BoutonComponent } from '../../shared/ui/bouton.component';

@Component({
  selector: 'app-admin-vue',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  // FormsModule : le formulaire d'import n'a pas de formGroup, il lui faut
  // NgForm pour que (ngSubmit) fonctionne.
  imports: [ReactiveFormsModule, FormsModule, DateCampusPipe, BoutonComponent],
  templateUrl: './admin-vue.component.html',
  styleUrl: './admin.css'
})
export class AdminVueComponent {
  readonly staff = input(false);
  readonly administrateur = input(false);
  /** A9 — la confirmation d'anonymisation est affichée. */
  readonly anonymisationPrete = input(false);
  readonly message = input('');
  readonly erreur = input('');
  readonly filieres = input<Filiere[]>([]);
  readonly signalements = input<Signalement[]>([]);
  readonly journal = input<Audit[]>([]);
  readonly pageAudit = input(0);
  readonly totalAudit = input(0);
  readonly rapport = input<RapportImport | null>(null);
  readonly jeton = input('');
  readonly campus = input.required<FormGroup>();
  readonly lien = input.required<FormGroup>();
  readonly invitation = input.required<FormGroup>();
  readonly annonce = input.required<FormGroup>();
  readonly filiere = input.required<FormGroup>();
  readonly groupe = input.required<FormGroup>();
  readonly compte = input.required<FormGroup>();
  readonly sanction = input.required<FormGroup>();
  readonly enregistrerCampus = output<void>();
  readonly lierParent = output<void>();
  readonly inviter = output<void>();
  readonly publierAnnonce = output<void>();
  readonly creerFiliere = output<void>();
  readonly creerGroupe = output<void>();
  readonly choisirFichier = output<Event>();
  readonly importer = output<void>();
  readonly suspendre = output<void>();
  /** A9 — demande de confirmation puis anonymisation du compte. */
  readonly confirmerAnonymisation = output<void>();
  readonly anonymiser = output<void>();
  readonly activer = output<void>();
  readonly prendre = output<Signalement>();
  readonly sanctionner = output<Signalement>();
  readonly suiteAudit = output<void>();

  typeSanction(): string {
    return String(this.sanction().get('type')?.value ?? '');
  }
}
