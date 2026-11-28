import { DateCampusPipe } from '../../core/date-campus.pipe';
import { ChangeDetectionStrategy, Component, DestroyRef, ElementRef, effect, inject, input, output, viewChild } from '@angular/core';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Commentaire, Media, Publication, Sondage, Story } from '../../core/social.service';
import { BoutonComponent } from '../../shared/ui/bouton.component';

@Component({
  selector: 'app-fil-vue',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [ReactiveFormsModule, DateCampusPipe, BoutonComponent],
  templateUrl: './fil-vue.component.html',
  styleUrl: './social.css'
})
export class FilVueComponent {
  readonly stories = input<Story[]>([]);
  readonly publications = input<Publication[]>([]);
  readonly commentaires = input<Record<string, Commentaire[]>>({});
  readonly medias = input<Record<string, Media[]>>({});
  readonly sondages = input<Record<string, Sondage>>({});
  readonly apercus = input<Record<string, string>>({});
  readonly ouvert = input<string | null>(null);
  readonly repondA = input<string | null>(null);
  readonly page = input(0);
  readonly total = input(0);
  readonly moi = input('');
  readonly erreur = input('');
  readonly message = input('');
  readonly signale = input<string | null>(null);
  readonly signaleCommentaire = input<string | null>(null);
  /** A5 — publication dont le formulaire de correction est ouvert. */
  readonly editee = input<string | null>(null);
  readonly form = input.required<FormGroup>();
  readonly reponse = input.required<FormGroup>();
  readonly motif = input.required<FormGroup>();
  readonly storyForm = input.required<FormGroup>();
  /** A5 — formulaire de correction d'une de ses publications. */
  readonly edition = input.required<FormGroup>();
  readonly publierStory = output<void>();
  readonly publier = output<void>();
  readonly choisirFichier = output<Event>();
  readonly voter = output<{ publication: Publication; optionId: string }>();
  readonly ouvrirMedia = output<Media>();
  readonly reagir = output<{ publication: Publication; type: string }>();
  readonly retirer = output<Publication>();
  readonly voir = output<Publication>();
  readonly ouvrirSignalement = output<Publication>();
  readonly joindre = output<{ publication: Publication; evenement: Event }>();
  readonly signaler = output<Publication>();
  readonly preparerReponse = output<Commentaire>();
  readonly ouvrirSignalementCommentaire = output<Commentaire>();
  readonly signalerCommentaire = output<Commentaire>();
  readonly commenter = output<Publication>();
  readonly suite = output<void>();
  /** A5 — ouvrir le formulaire de correction / enregistrer la correction. */
  readonly editer = output<Publication>();
  readonly enregistrer = output<Publication>();
  private readonly sentinelle = viewChild<ElementRef<HTMLElement>>('sentinelle');
  private observateur: IntersectionObserver | null = null;

  constructor() {
    const destruction = inject(DestroyRef);
    destruction.onDestroy(() => this.observateur?.disconnect());
    effect(() => {
      const element = this.sentinelle()?.nativeElement;
      this.observateur?.disconnect();
      if (!element) {
        return;
      }
      this.observateur = new IntersectionObserver(entrees => {
        if (entrees.some(entree => entree.isIntersecting)) {
          this.suite.emit();
        }
      });
      this.observateur.observe(element);
    });
  }

  fichiers(id: string): Media[] {
    return this.medias()[id] ?? [];
  }

  sondageDe(id: string): Sondage | null {
    return this.sondages()[id] ?? null;
  }

  avecSondage(): boolean {
    return this.form().get('avecSondage')?.value === true;
  }
}
