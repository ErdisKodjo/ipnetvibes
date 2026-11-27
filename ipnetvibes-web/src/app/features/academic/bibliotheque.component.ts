import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { AdminService, Filiere } from '../../core/admin.service';
import { AcademicService, DocumentBibliotheque, Enfant } from '../../core/academic.service';
import { messageApi } from '../../core/message-api';
import { SessionService } from '../../core/session.service';
import { BibliothequeVueComponent } from './bibliotheque-vue.component';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-bibliotheque',
  standalone: true,
  imports: [BibliothequeVueComponent],
  templateUrl: './bibliotheque.component.html'
})
export class BibliothequeComponent {
  private readonly academic = inject(AcademicService);
  private readonly admin = inject(AdminService);
  private readonly session = inject(SessionService);
  private readonly fb = inject(FormBuilder);

  readonly role = this.session.lire()?.role ?? '';
  readonly depot = this.role === 'ENSEIGNANT' || this.role === 'ADMINISTRATIF' || this.role === 'ADMINISTRATEUR';
  readonly parent = this.role === 'PARENT';
  readonly documents = signal<DocumentBibliotheque[]>([]);
  readonly filieres = signal<Filiere[]>([]);
  readonly enfants = signal<Enfant[]>([]);
  readonly filiereId = signal('');
  readonly erreur = signal('');
  readonly message = signal('');
  fichier: File | null = null;
  readonly form = this.fb.nonNullable.group({
    titre: ['', Validators.required]
  });

  constructor() {
    if (this.depot) {
      this.admin.filieres().subscribe({
        next: filieres => {
          this.filieres.set(filieres);
          if (filieres.length > 0) {
            this.choisirFiliere(filieres[0].publicId);
          }
        },
        error: erreur => this.erreur.set(messageApi(erreur))
      });
      return;
    }
    if (this.parent) {
      this.academic.enfants().subscribe({
        next: enfants => {
          this.enfants.set(enfants);
          const premier = enfants.find(enfant => enfant.filiereId);
          if (premier?.filiereId) {
            this.choisirFiliere(premier.filiereId);
          }
        },
        error: erreur => this.erreur.set(messageApi(erreur))
      });
      return;
    }
    this.session.profil().subscribe({
      next: profil => {
        if (!profil.filiereId) {
          this.erreur.set('Ce compte n\'est rattaché à aucune filière.');
          return;
        }
        this.choisirFiliere(profil.filiereId);
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  choisirFiliere(filiereId: string): void {
    this.filiereId.set(filiereId);
    this.academic.bibliotheque(filiereId).subscribe({
      next: documents => this.documents.set(documents),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  choisirEnfant(etudiantId: string): void {
    const enfant = this.enfants().find(item => item.publicId === etudiantId);
    if (!enfant?.filiereId) {
      this.documents.set([]);
      this.filiereId.set('');
      this.erreur.set('Cet étudiant n\'est rattaché à aucune filière.');
      return;
    }
    this.erreur.set('');
    this.choisirFiliere(enfant.filiereId);
  }

  choisirFichier(evenement: Event): void {
    const entree = evenement.target as HTMLInputElement;
    this.fichier = entree.files && entree.files.length > 0 ? entree.files[0] : null;
  }

  deposer(): void {
    if (this.form.invalid || !this.fichier || !this.filiereId()) {
      this.form.markAllAsTouched();
      this.erreur.set(this.fichier ? '' : 'Choisissez un fichier.');
      return;
    }
    this.academic.deposerDocument(this.filiereId(), this.form.getRawValue().titre, this.fichier).subscribe({
      next: () => {
        this.form.reset({ titre: '' });
        this.fichier = null;
        this.message.set('Document déposé.');
        this.choisirFiliere(this.filiereId());
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  telecharger(document: DocumentBibliotheque): void {
    this.academic.telechargerDocument(document);
  }
}
