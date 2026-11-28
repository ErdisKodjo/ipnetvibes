import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { AdminService, Audit, Filiere, RapportImport, Signalement } from '../../core/admin.service';
import { EtablissementService } from '../../core/etablissement.service';
import { MessagerieService } from '../../core/messagerie.service';
import { SessionService } from '../../core/session.service';
import { messageApi } from '../../core/message-api';
import { AdminVueComponent } from './admin-vue.component';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-admin',
  standalone: true,
  imports: [AdminVueComponent],
  templateUrl: './admin.component.html'
})
export class AdminComponent {
  private readonly admin = inject(AdminService);
  private readonly etablissement = inject(EtablissementService);
  private readonly messagerie = inject(MessagerieService);
  private readonly session = inject(SessionService);
  private readonly fb = inject(FormBuilder);

  readonly role = this.session.lire()?.role ?? '';
  readonly staff = this.role === 'ADMINISTRATEUR' || this.role === 'ADMINISTRATIF';
  readonly administrateur = this.role === 'ADMINISTRATEUR';
  readonly filieres = signal<Filiere[]>([]);
  readonly signalements = signal<Signalement[]>([]);
  readonly journal = signal<Audit[]>([]);
  readonly pageAudit = signal(0);
  readonly totalAudit = signal(0);
  readonly rapport = signal<RapportImport | null>(null);
  readonly erreur = signal('');
  readonly message = signal('');
  fichier: File | null = null;

  readonly annonce = this.fb.nonNullable.group({
    titre: ['', Validators.required],
    message: ['', Validators.required],
    prioritaire: [false],
    role: [''],
    filiereId: ['']
  });
  readonly filiere = this.fb.nonNullable.group({
    nom: ['', Validators.required],
    niveau: ['', Validators.required]
  });
  readonly groupe = this.fb.nonNullable.group({
    nom: ['', Validators.required],
    filiereId: ['', Validators.required]
  });
  readonly compte = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]]
  });
  readonly sanction = this.fb.nonNullable.group({
    type: ['AVERTIR', Validators.required],
    dureeHeures: [24]
  });
  readonly campus = this.fb.nonNullable.group({
    nom: ['', Validators.required],
    fuseau: ['Europe/Paris', Validators.required],
    annee: ['2026-2027', Validators.required]
  });
  readonly lien = this.fb.nonNullable.group({
    parent: ['', [Validators.required, Validators.email]],
    etudiant: ['', [Validators.required, Validators.email]]
  });
  readonly invitation = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    role: ['ETUDIANT', Validators.required],
    filiereId: ['']
  });
  readonly jeton = signal('');
  /** A9 — la confirmation d'anonymisation est affichée. */
  readonly anonymisationPrete = signal(false);

  constructor() {
    if (!this.staff) {
      return;
    }
    this.admin.filieres().subscribe({
      next: liste => this.filieres.set(liste),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
    this.chargerSignalements();
    this.etablissement.charger().subscribe({
      next: campus => this.campus.setValue({ nom: campus.nom, fuseau: campus.fuseau, annee: campus.annee }),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
    if (this.administrateur) {
      this.chargerAudit(0);
    }
  }

  publierAnnonce(): void {
    if (this.annonce.invalid) {
      this.annonce.markAllAsTouched();
      return;
    }
    const valeur = this.annonce.getRawValue();
    this.admin.publierAnnonce({
      titre: valeur.titre,
      message: valeur.message,
      prioritaire: valeur.prioritaire,
      role: valeur.role || null,
      filiereId: valeur.filiereId || null,
      groupeId: null
    }).subscribe({
      next: () => {
        this.annonce.reset({ titre: '', message: '', prioritaire: false, role: '', filiereId: '' });
        this.message.set('Annonce publiée.');
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  creerFiliere(): void {
    if (this.filiere.invalid) {
      this.filiere.markAllAsTouched();
      return;
    }
    const valeur = this.filiere.getRawValue();
    this.admin.creerFiliere(valeur.nom, valeur.niveau).subscribe({
      next: cree => {
        this.filieres.update(liste => [...liste, cree]);
        this.filiere.reset({ nom: '', niveau: '' });
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  creerGroupe(): void {
    if (this.groupe.invalid) {
      this.groupe.markAllAsTouched();
      return;
    }
    const valeur = this.groupe.getRawValue();
    this.admin.creerGroupe(valeur.nom, valeur.filiereId).subscribe({
      next: () => this.groupe.reset({ nom: '', filiereId: '' }),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  choisirFichier(evenement: Event): void {
    const entree = evenement.target as HTMLInputElement;
    this.fichier = entree.files && entree.files.length > 0 ? entree.files[0] : null;
  }

  importer(): void {
    if (!this.fichier) {
      this.erreur.set('Choisissez un fichier CSV.');
      return;
    }
    this.admin.importer(this.fichier).subscribe({
      next: rapport => {
        this.rapport.set(rapport);
        this.fichier = null;
        this.erreur.set('');
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  suspendre(): void {
    this.agirCompte(true);
  }

  activer(): void {
    this.agirCompte(false);
  }

  /** A9 — afficher la confirmation d'anonymisation du compte ciblé. */
  confirmerAnonymisation(): void {
    if (this.compte.invalid) {
      this.compte.markAllAsTouched();
      return;
    }
    this.anonymisationPrete.set(true);
    this.message.set('');
    this.erreur.set('');
  }

  /** A9 — anonymiser définitivement le compte ciblé (identité et contenus personnels). */
  anonymiser(): void {
    if (this.compte.invalid) {
      this.compte.markAllAsTouched();
      return;
    }
    this.messagerie.chercher(this.compte.getRawValue().email).subscribe({
      next: personne => {
        this.admin.anonymiser(personne.publicId).subscribe({
          next: () => {
            this.anonymisationPrete.set(false);
            this.message.set(`${personne.prenom} ${personne.nom} est anonymisé : « Membre supprimé ».`);
          },
          error: erreur => this.erreur.set(messageApi(erreur))
        });
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  prendre(signalement: Signalement): void {
    this.admin.prendre(signalement.publicId).subscribe({
      next: () => this.chargerSignalements(),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  sanctionner(signalement: Signalement): void {
    const valeur = this.sanction.getRawValue();
    const duree = valeur.type === 'BANNIR_TEMPORAIREMENT' ? valeur.dureeHeures : null;
    this.admin.sanctionner(signalement.publicId, valeur.type, duree).subscribe({
      next: () => this.chargerSignalements(),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  suiteAudit(): void {
    this.chargerAudit(this.pageAudit() + 1);
  }

  enregistrerCampus(): void {
    if (this.campus.invalid) {
      this.campus.markAllAsTouched();
      return;
    }
    const valeur = this.campus.getRawValue();
    this.etablissement.enregistrer(valeur.nom, valeur.fuseau, valeur.annee).subscribe({
      next: () => this.message.set('Établissement enregistré.'),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  lierParent(): void {
    if (this.lien.invalid) {
      this.lien.markAllAsTouched();
      return;
    }
    const valeur = this.lien.getRawValue();
    forkJoin({
      parent: this.messagerie.chercher(valeur.parent),
      etudiant: this.messagerie.chercher(valeur.etudiant)
    }).subscribe({
      next: trouve => this.admin.lierParent(trouve.parent.publicId, trouve.etudiant.publicId).subscribe({
        next: () => {
          this.lien.reset({ parent: '', etudiant: '' });
          this.message.set('Parent lié à l\'étudiant.');
        },
        error: erreur => this.erreur.set(messageApi(erreur))
      }),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  inviter(): void {
    if (this.invitation.invalid) {
      this.invitation.markAllAsTouched();
      return;
    }
    const valeur = this.invitation.getRawValue();
    this.admin.inviter(valeur.email, valeur.role, valeur.filiereId || null).subscribe({
      next: reponse => {
        this.jeton.set(reponse.token);
        this.message.set(reponse.message);
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  private agirCompte(suspendre: boolean): void {
    if (this.compte.invalid) {
      this.compte.markAllAsTouched();
      return;
    }
    this.messagerie.chercher(this.compte.getRawValue().email).subscribe({
      next: personne => {
        const appel = suspendre ? this.admin.suspendre(personne.publicId) : this.admin.activer(personne.publicId);
        appel.subscribe({
          next: () => this.message.set(suspendre ? `${personne.prenom} ${personne.nom} est suspendu.` : `${personne.prenom} ${personne.nom} est actif.`),
          error: erreur => this.erreur.set(messageApi(erreur))
        });
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  private chargerSignalements(): void {
    this.admin.signalements().subscribe({
      next: liste => this.signalements.set(liste),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  private chargerAudit(page: number): void {
    this.admin.audit(page).subscribe({
      next: resultat => {
        this.pageAudit.set(resultat.page);
        this.totalAudit.set(resultat.total);
        this.journal.update(actuel => page === 0 ? resultat.contenu : [...actuel, ...resultat.contenu]);
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }
}
