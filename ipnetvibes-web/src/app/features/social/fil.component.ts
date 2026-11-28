import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { forkJoin, of } from 'rxjs';
import { catchError, map, switchMap } from 'rxjs/operators';
import { Commentaire, Media, Publication, SocialService, Sondage, Story } from '../../core/social.service';
import { SessionService } from '../../core/session.service';
import { messageApi } from '../../core/message-api';
import { FilVueComponent } from './fil-vue.component';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-fil',
  standalone: true,
  imports: [FilVueComponent],
  templateUrl: './fil.component.html'
})
export class FilComponent {
  private readonly social = inject(SocialService);
  private readonly session = inject(SessionService);
  private readonly fb = inject(FormBuilder);

  readonly publications = signal<Publication[]>([]);
  readonly stories = signal<Story[]>([]);
  readonly commentaires = signal<Record<string, Commentaire[]>>({});
  readonly medias = signal<Record<string, Media[]>>({});
  readonly sondages = signal<Record<string, Sondage>>({});
  readonly apercus = signal<Record<string, string>>({});
  readonly ouvert = signal<string | null>(null);
  readonly repondA = signal<string | null>(null);
  /** A4 — curseur du fil : couple (date, identifiant) du dernier élément reçu. */
  readonly curseurDate = signal<string | null>(null);
  readonly curseurId = signal<string | null>(null);
  /** A4 — le serveur signale qu'une page suivante existe. */
  readonly suiteDisponible = signal(false);
  /** A6 — hashtag filtrant le fil, vide quand aucun filtre n'est actif. */
  readonly hashtag = signal('');
  readonly moi = signal('');
  readonly erreur = signal('');
  readonly message = signal('');
  readonly signale = signal<string | null>(null);
  readonly signaleCommentaire = signal<string | null>(null);
  /** A5 — publication en cours de correction par son auteur. */
  readonly editee = signal<string | null>(null);
  private chargement = false;
  fichier: File | null = null;
  readonly form = this.fb.nonNullable.group({
    texte: ['', Validators.required],
    visibilite: ['ETABLISSEMENT', Validators.required],
    avecSondage: [false],
    question: [''],
    option1: [''],
    option2: [''],
    cloture: ['']
  });
  readonly reponse = this.fb.nonNullable.group({
    texte: ['', Validators.required]
  });
  readonly motif = this.fb.nonNullable.group({
    texte: ['', Validators.required]
  });
  readonly storyForm = this.fb.nonNullable.group({
    texte: ['', Validators.required],
    expireLe: ['', Validators.required]
  });
  /** A5 — correction d'une de ses publications (fenêtre serveur : 15 minutes). */
  readonly edition = this.fb.nonNullable.group({
    texte: ['', Validators.required]
  });

  /** A17 — clé du brouillon local du compositeur, propre à ce navigateur. */
  private static readonly CLE_BROUILLON = 'ipnet.brouillon';
  /** A17 — le brouillon restauré s'affiche dans le compositeur. */
  readonly brouillonRestaure = signal(false);

  constructor() {
    const destruction = inject(DestroyRef);
    destruction.onDestroy(() => this.liberer());
    this.session.profil().subscribe({ next: profil => this.moi.set(profil.publicId) });
    this.restaurerBrouillon();
    // A17 — chaque frappe du compositeur est sauvegardée localement :
    // une publication interrompue se reprend au retour.
    this.form.valueChanges
      .pipe(takeUntilDestroyed(destruction))
      .subscribe(() => this.sauverBrouillon());
    this.chargerStories();
    this.charger();
  }

  /** A17 — mémorise le compositeur en cours dans le navigateur. */
  private sauverBrouillon(): void {
    const valeur = this.form.getRawValue();
    try {
      localStorage.setItem(FilComponent.CLE_BROUILLON, JSON.stringify(valeur));
    } catch {
      // Stockage plein ou refusé : le brouillon est un confort, jamais bloquant.
    }
  }

  /** A17 — restitue le brouillon au retour sur le fil, s'il y en a un. */
  private restaurerBrouillon(): void {
    try {
      const brut = localStorage.getItem(FilComponent.CLE_BROUILLON);
      if (!brut) {
        return;
      }
      const valeur = JSON.parse(brut) as Partial<{
        texte: string; visibilite: string; avecSondage: boolean;
        question: string; option1: string; option2: string; cloture: string;
      }>;
      if (valeur.texte && String(valeur.texte).trim()) {
        this.form.patchValue(valeur);
        this.brouillonRestaure.set(true);
      }
    } catch {
      localStorage.removeItem(FilComponent.CLE_BROUILLON);
    }
  }

  /** A17 — abandonne le brouillon (bouton « Effacer » du compositeur). */
  abandonnerBrouillon(): void {
    localStorage.removeItem(FilComponent.CLE_BROUILLON);
    this.brouillonRestaure.set(false);
    this.form.reset({ texte: '', visibilite: 'ETABLISSEMENT', avecSondage: false, question: '', option1: '', option2: '', cloture: '' });
  }

  publierStory(): void {
    if (this.storyForm.invalid) {
      this.storyForm.markAllAsTouched();
      return;
    }
    const valeur = this.storyForm.getRawValue();
    this.social.publierStory(valeur.texte, new Date(valeur.expireLe).toISOString()).subscribe({
      next: () => {
        this.storyForm.reset({ texte: '', expireLe: '' });
        this.message.set('Story publiée.');
        this.chargerStories();
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  choisirFichier(evenement: Event): void {
    const entree = evenement.target as HTMLInputElement;
    this.fichier = entree.files && entree.files.length > 0 ? entree.files[0] : null;
  }

  publier(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const valeur = this.form.getRawValue();
    const fichier = this.fichier;
    if (valeur.avecSondage && (!valeur.question.trim() || !valeur.option1.trim() || !valeur.option2.trim() || !valeur.cloture)) {
      this.erreur.set('Le sondage indique une question, deux choix et une clôture.');
      return;
    }
    this.social.publier(valeur.texte, valeur.visibilite).subscribe({
      next: publication => {
        const suite = () => {
          this.form.reset({ texte: '', visibilite: 'ETABLISSEMENT', avecSondage: false, question: '', option1: '', option2: '', cloture: '' });
          // A17 — publié : le brouillon local ne sert plus.
          localStorage.removeItem(FilComponent.CLE_BROUILLON);
          this.brouillonRestaure.set(false);
          this.fichier = null;
          this.publications.set([]);
          this.curseurDate.set(null);
          this.curseurId.set(null);
          this.charger();
        };
        const joindre = () => {
          if (!fichier) {
            suite();
            return;
          }
          this.social.joindre(publication.publicId, fichier).subscribe({
            next: suite,
            error: erreur => this.erreur.set(messageApi(erreur))
          });
        };
        if (!valeur.avecSondage) {
          joindre();
          return;
        }
        this.social.creerSondage(publication.publicId, {
          question: valeur.question.trim(),
          cloture: new Date(valeur.cloture).toISOString(),
          options: [valeur.option1.trim(), valeur.option2.trim()]
        }).subscribe({
          next: joindre,
          error: erreur => this.erreur.set(messageApi(erreur))
        });
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  joindre(publication: Publication, evenement: Event): void {
    const fichier = (evenement.target as HTMLInputElement).files?.[0];
    if (!fichier) {
      return;
    }
    this.social.joindre(publication.publicId, fichier).subscribe({
      next: () => {
        this.publications.set([]);
        this.curseurDate.set(null);
        this.curseurId.set(null);
        this.charger();
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  ouvrirMedia(media: Media): void {
    this.social.contenuMedia(media.publicId).subscribe({
      next: blob => {
        const lien = document.createElement('a');
        lien.href = URL.createObjectURL(blob);
        lien.download = media.nomFichier;
        lien.click();
        URL.revokeObjectURL(lien.href);
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  voir(publication: Publication): void {
    if (this.ouvert() === publication.publicId) {
      this.ouvert.set(null);
      this.repondA.set(null);
      return;
    }
    this.social.commentaires(publication.publicId).subscribe({
      next: liste => {
        this.commentaires.update(actuel => ({ ...actuel, [publication.publicId]: liste }));
        this.ouvert.set(publication.publicId);
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  preparerReponse(commentaire: Commentaire): void {
    this.repondA.set(this.repondA() === commentaire.publicId ? null : commentaire.publicId);
  }

  commenter(publication: Publication): void {
    if (this.reponse.invalid) {
      return;
    }
    this.social.commenter(publication.publicId, this.reponse.getRawValue().texte, this.repondA()).subscribe({
      next: () => {
        this.reponse.reset({ texte: '' });
        this.repondA.set(null);
        this.voirApres(publication.publicId);
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  reagir(publication: Publication, type: string): void {
    this.social.reagir(publication.publicId, type).subscribe({
      next: reaction => this.message.set(`${reaction.type} enregistré`),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  retirer(publication: Publication): void {
    this.social.retirerReaction(publication.publicId).subscribe({
      next: () => this.message.set('Réaction retirée.'),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  ouvrirSignalement(publication: Publication): void {
    this.signaleCommentaire.set(null);
    this.signale.set(this.signale() === publication.publicId ? null : publication.publicId);
  }

  /** A5 — ouvre le formulaire de correction prérempli avec le texte actuel. */
  editer(publication: Publication): void {
    this.editee.set(this.editee() === publication.publicId ? null : publication.publicId);
    this.edition.reset({ texte: publication.texte });
  }

  /** A5 — enregistre la correction ; le serveur refuse au-delà de 15 minutes. */
  enregistrerEdition(publication: Publication): void {
    if (this.edition.invalid) {
      this.edition.markAllAsTouched();
      return;
    }
    this.social.modifierPublication(publication.publicId, this.edition.getRawValue().texte).subscribe({
      next: () => {
        this.editee.set(null);
        this.message.set('Publication corrigée.');
        this.erreur.set('');
        this.publications.set([]);
        this.curseurDate.set(null);
        this.curseurId.set(null);
        this.charger();
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  ouvrirSignalementCommentaire(commentaire: Commentaire): void {
    this.signale.set(null);
    this.signaleCommentaire.set(this.signaleCommentaire() === commentaire.publicId ? null : commentaire.publicId);
  }

  signaler(publication: Publication): void {
    if (this.motif.invalid) {
      this.motif.markAllAsTouched();
      return;
    }
    this.social.signaler(publication.publicId, this.motif.getRawValue().texte).subscribe({
      next: () => {
        this.motif.reset({ texte: '' });
        this.signale.set(null);
        this.message.set('Signalement envoyé.');
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  signalerCommentaire(commentaire: Commentaire): void {
    if (this.motif.invalid) {
      this.motif.markAllAsTouched();
      return;
    }
    this.social.signalerCommentaire(commentaire.publicId, this.motif.getRawValue().texte).subscribe({
      next: () => {
        this.motif.reset({ texte: '' });
        this.signaleCommentaire.set(null);
        this.message.set('Signalement envoyé.');
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  /** A6 — filtrer le fil par un hashtag cliqué dans une publication. */
  filtrerHashtag(hashtag: string): void {
    this.hashtag.set(hashtag);
    this.publications.set([]);
    this.curseurDate.set(null);
    this.curseurId.set(null);
    this.charger();
  }

  /** A6 — retirer le filtre hashtag et recharger le fil complet. */
  retirerHashtag(): void {
    if (!this.hashtag()) {
      return;
    }
    this.hashtag.set('');
    this.publications.set([]);
    this.curseurDate.set(null);
    this.curseurId.set(null);
    this.charger();
  }

  suite(): void {
    // A4 — le drapeau « suite » du serveur décide, plus de comptage de page.
    if (this.chargement || !this.suiteDisponible()) {
      return;
    }
    this.charger();
  }

  voter(publication: Publication, optionId: string): void {
    this.social.voter(publication.publicId, optionId).subscribe({
      next: sondage => this.sondages.update(actuel => ({ ...actuel, [publication.publicId]: sondage })),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  private chargerStories(): void {
    this.social.stories().subscribe({
      next: stories => this.stories.set(stories),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  private charger(): void {
    // A4 — pagination par curseur (keyset) : le couple (date, id) du
    // dernier élément reçu borne la requête suivante ; rien n'est sauté
    // ni répété quand de nouvelles publications arrivent.
    this.chargement = true;
    this.erreur.set('');
    const curseurDate = this.curseurDate();
    const curseurId = this.curseurId();
    const premiere = this.publications().length === 0;
    this.social.filCurseur(premiere ? null : curseurDate, premiere ? null : curseurId, 10, this.hashtag() || undefined).pipe(
      switchMap(resultat => {
        if (resultat.contenu.length === 0) {
          return of({ resultat, groupes: [] as { id: string; liste: Media[]; sondage: Sondage | null }[] });
        }
        return forkJoin(resultat.contenu.map(publication =>
          forkJoin({
            liste: this.social.medias(publication.publicId),
            sondage: this.social.sondage(publication.publicId).pipe(catchError(() => of(null)))
          }).pipe(map(charge => ({ id: publication.publicId, liste: charge.liste, sondage: charge.sondage })))
        )).pipe(map(groupes => ({ resultat, groupes })));
      })
    ).subscribe({
      next: ({ resultat, groupes }) => {
        this.suiteDisponible.set(resultat.suite);
        this.curseurDate.set(resultat.curseurDate);
        this.curseurId.set(resultat.curseurId);
        this.publications.update(actuel => premiere ? resultat.contenu : [...actuel, ...resultat.contenu]);
        if (premiere) {
          this.liberer();
        }
        this.medias.update(actuel => {
          const suivant = premiere ? {} : { ...actuel };
          groupes.forEach(groupe => {
            suivant[groupe.id] = groupe.liste;
          });
          return suivant;
        });
        this.sondages.update(actuel => {
          const suivant = premiere ? {} : { ...actuel };
          groupes.forEach(groupe => {
            if (groupe.sondage) {
              suivant[groupe.id] = groupe.sondage;
            }
          });
          return suivant;
        });
        groupes.forEach(groupe => groupe.liste
          .filter(media => media.typeMime.startsWith('image/'))
          .forEach(media => this.apercu(media)));
        this.chargement = false;
      },
      error: erreur => {
        this.chargement = false;
        this.erreur.set(messageApi(erreur));
      }
    });
  }

  private apercu(media: Media): void {
    // A7 — le fil affiche la miniature ; l'original ne part qu'au clic.
    this.social.miniatureMedia(media.publicId).subscribe({
      next: blob => this.apercus.update(actuel => ({ ...actuel, [media.publicId]: URL.createObjectURL(blob) })),
      error: () => {
        // Pas de miniature (non-image ou plus étroit que 640 px) :
        // l'original sert d'aperçu.
        this.social.contenuMedia(media.publicId).subscribe({
          next: blob => this.apercus.update(actuel => ({ ...actuel, [media.publicId]: URL.createObjectURL(blob) }))
        });
      }
    });
  }

  private voirApres(id: string): void {
    this.social.commentaires(id).subscribe({
      next: liste => this.commentaires.update(actuel => ({ ...actuel, [id]: liste }))
    });
  }

  private liberer(): void {
    Object.values(this.apercus()).forEach(url => URL.revokeObjectURL(url));
    this.apercus.set({});
  }
}
