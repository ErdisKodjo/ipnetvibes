import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { AcademicService, CoursDetail, Devoir, GroupeTravail, Note, QuestionForum, QuizResume, ReponseForum } from '../../core/academic.service';
import { MessagerieService } from '../../core/messagerie.service';
import { messageApi } from '../../core/message-api';
import { SessionService } from '../../core/session.service';
import { CoursDetailVueComponent } from './cours-detail-vue.component';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-cours-detail',
  standalone: true,
  imports: [CoursDetailVueComponent],
  templateUrl: './cours-detail.component.html'
})
export class CoursDetailComponent {
  private readonly academic = inject(AcademicService);
  private readonly route = inject(ActivatedRoute);
  private readonly session = inject(SessionService);
  private readonly fb = inject(FormBuilder);
  private readonly annuaire = inject(MessagerieService);

  readonly cours = signal<CoursDetail | null>(null);
  readonly devoirs = signal<Devoir[]>([]);
  readonly notes = signal<Note[]>([]);
  readonly quizs = signal<QuizResume[]>([]);
  readonly groupes = signal<GroupeTravail[]>([]);
  readonly questions = signal<QuestionForum[]>([]);
  readonly reponses = signal<Record<string, ReponseForum[]>>({});
  readonly questionOuverte = signal<string | null>(null);
  readonly moi = signal('');
  readonly moyenne = signal<number | null>(null);
  readonly erreur = signal('');
  readonly message = signal('');
  readonly etudiant = this.session.lire()?.role === 'ETUDIANT';
  readonly enseignant = this.session.lire()?.role === 'ENSEIGNANT' || this.session.lire()?.role === 'ADMINISTRATEUR';
  readonly quizForm = this.fb.nonNullable.group({
    titre: ['', Validators.required],
    tentativesMax: [1, [Validators.required, Validators.min(1)]],
    dureeMin: [15, [Validators.required, Validators.min(1)]],
    type: ['QCM', Validators.required],
    enonce: ['', Validators.required],
    choix: ['3|4'],
    bonne: [2],
    attendue: [''],
    gauche1: [''],
    droite1: [''],
    gauche2: [''],
    droite2: ['']
  });
  readonly chapitreForm = this.fb.nonNullable.group({
    titre: ['', Validators.required],
    ordre: [1, [Validators.required, Validators.min(1)]]
  });
  readonly devoirForm = this.fb.nonNullable.group({
    titre: ['', Validators.required],
    consigne: ['', Validators.required],
    dateLimite: ['', Validators.required],
    bareme: [20, [Validators.required, Validators.min(1)]],
    autoriseRetard: [false]
  });
  readonly personneForm = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]]
  });
  readonly groupeForm = this.fb.nonNullable.group({
    nom: ['', Validators.required]
  });
  readonly questionForm = this.fb.nonNullable.group({
    titre: ['', Validators.required],
    texte: ['', Validators.required]
  });
  readonly reponseForm = this.fb.nonNullable.group({
    texte: ['', Validators.required]
  });
  readonly noteForm = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    valeur: [10, Validators.required],
    bareme: [20, [Validators.required, Validators.min(1)]],
    appreciation: ['']
  });
  ressourceTitre = '';
  private coursId = '';

  constructor() {
    const id = this.route.snapshot.paramMap.get('id') ?? '';
    this.coursId = id;
    this.academic.detail(id).subscribe({
      next: cours => this.cours.set(cours),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
    this.academic.devoirs(id).subscribe({
      next: devoirs => this.devoirs.set(devoirs),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
    this.academic.notes(id).subscribe({
      next: notes => this.notes.set(notes),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
    this.academic.moyenne(id).subscribe({
      next: reponse => this.moyenne.set(reponse.moyenne),
      error: () => this.moyenne.set(null)
    });
    this.chargerQuiz();
    this.chargerGroupes();
    this.chargerForum();
    this.session.profil().subscribe({ next: profil => this.moi.set(profil.publicId) });
  }

  creerGroupe(): void {
    if (this.groupeForm.invalid) {
      this.groupeForm.markAllAsTouched();
      return;
    }
    this.academic.creerGroupeTravail(this.coursId, this.groupeForm.getRawValue().nom).subscribe({
      next: () => {
        this.groupeForm.reset({ nom: '' });
        this.message.set('Groupe créé.');
        this.chargerGroupes();
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  ajouterMembre(groupe: GroupeTravail, email: string): void {
    const adresse = email.trim();
    if (!adresse) {
      return;
    }
    this.annuaire.chercher(adresse).subscribe({
      next: personne => this.academic.ajouterMembre(groupe.publicId, personne.publicId).subscribe({
        next: jour => {
          this.groupes.update(liste => liste.map(item => item.publicId === jour.publicId ? jour : item));
          this.message.set('Membre ajouté.');
        },
        error: erreur => this.erreur.set(messageApi(erreur))
      }),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  quitter(groupe: GroupeTravail): void {
    this.academic.retirerMembre(groupe.publicId, this.moi()).subscribe({
      next: jour => {
        this.groupes.update(liste => liste.map(item => item.publicId === jour.publicId ? jour : item));
        this.message.set('Vous avez quitté le groupe.');
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  ouvrirQuestion(question: QuestionForum): void {
    if (this.questionOuverte() === question.publicId) {
      this.questionOuverte.set(null);
      return;
    }
    this.academic.reponsesForum(question.publicId).subscribe({
      next: liste => {
        this.reponses.update(actuel => ({ ...actuel, [question.publicId]: liste }));
        this.questionOuverte.set(question.publicId);
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  poserQuestion(): void {
    if (this.questionForm.invalid) {
      this.questionForm.markAllAsTouched();
      return;
    }
    const valeur = this.questionForm.getRawValue();
    this.academic.poserQuestion(this.coursId, valeur.titre, valeur.texte).subscribe({
      next: () => {
        this.questionForm.reset({ titre: '', texte: '' });
        this.message.set('Question publiée.');
        this.chargerForum();
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  repondre(question: QuestionForum): void {
    if (this.reponseForm.invalid) {
      this.reponseForm.markAllAsTouched();
      return;
    }
    this.academic.repondreForum(question.publicId, this.reponseForm.getRawValue().texte).subscribe({
      next: () => {
        this.reponseForm.reset({ texte: '' });
        this.message.set('Réponse publiée.');
        this.chargerForum();
        this.academic.reponsesForum(question.publicId).subscribe({
          next: liste => this.reponses.update(actuel => ({ ...actuel, [question.publicId]: liste }))
        });
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  telecharger(ressource: { publicId: string; titre: string; nomFichier: string }): void {
    this.academic.telecharger(ressource);
  }

  deposer(devoir: Devoir, evenement: Event): void {
    const entree = evenement.target as HTMLInputElement;
    const fichier = entree.files?.[0];
    if (!fichier) {
      return;
    }
    this.message.set('');
    this.academic.deposer(devoir.publicId, fichier).subscribe({
      next: rendu => {
        this.message.set(`${devoir.titre} : ${rendu.statut}`);
        this.devoirs.update(liste => liste.map(item => item.publicId === devoir.publicId ? { ...item, statut: rendu.statut } : item));
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  creerQuiz(): void {
    if (this.quizForm.invalid) {
      this.quizForm.markAllAsTouched();
      return;
    }
    const valeur = this.quizForm.getRawValue();
    const question = this.question(valeur);
    if (!question) {
      this.erreur.set('Complétez la question.');
      return;
    }
    this.academic.creerQuiz(this.coursId, {
      titre: valeur.titre,
      tentativesMax: valeur.tentativesMax,
      dureeMin: valeur.dureeMin,
      questions: [question]
    }).subscribe({
      next: cree => {
        this.message.set(`Quiz « ${cree.titre} » créé.`);
        this.chargerQuiz();
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  private chargerForum(): void {
    this.academic.forum(this.coursId).subscribe({
      next: questions => this.questions.set(questions),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  private chargerGroupes(): void {
    this.academic.groupesTravail(this.coursId).subscribe({
      next: groupes => this.groupes.set(groupes),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  private chargerQuiz(): void {
    this.academic.quiz(this.coursId).subscribe({
      next: quizs => this.quizs.set(quizs),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  private question(valeur: {
    type: string;
    enonce: string;
    choix: string;
    bonne: number;
    attendue: string;
    gauche1: string;
    droite1: string;
    gauche2: string;
    droite2: string;
  }): Record<string, unknown> | null {
    if (valeur.type === 'QCM') {
      const choix = valeur.choix.split('|').map(item => item.trim()).filter(item => item.length > 0);
      if (choix.length < 2 || valeur.bonne < 1 || valeur.bonne > choix.length) {
        return null;
      }
      return { type: 'QCM', enonce: valeur.enonce, bareme: 1, choix, bonneReponse: valeur.bonne - 1 };
    }
    if (valeur.type === 'ASSOCIATION') {
      if (!valeur.gauche1 || !valeur.droite1 || !valeur.gauche2 || !valeur.droite2) {
        return null;
      }
      return {
        type: 'ASSOCIATION',
        enonce: valeur.enonce,
        bareme: 1,
        paires: [
          { gauche: valeur.gauche1, droite: valeur.droite1 },
          { gauche: valeur.gauche2, droite: valeur.droite2 }
        ]
      };
    }
    if (!valeur.attendue.trim()) {
      return null;
    }
    return { type: valeur.type, enonce: valeur.enonce, bareme: 1, attendue: valeur.attendue.trim() };
  }

  ajouterChapitre(): void {
    if (this.chapitreForm.invalid) {
      this.chapitreForm.markAllAsTouched();
      return;
    }
    const valeur = this.chapitreForm.getRawValue();
    this.academic.chapitre(this.coursId, valeur.titre, valeur.ordre).subscribe({
      next: () => {
        this.chapitreForm.reset({ titre: '', ordre: valeur.ordre + 1 });
        this.recharger();
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  titreRessource(evenement: Event): void {
    this.ressourceTitre = (evenement.target as HTMLInputElement).value;
  }

  ajouterRessource(chapitreId: string, evenement: Event): void {
    const fichier = (evenement.target as HTMLInputElement).files?.[0];
    if (!fichier || !this.ressourceTitre.trim()) {
      this.erreur.set('Indiquez le titre puis le fichier.');
      return;
    }
    this.academic.ressource(chapitreId, this.ressourceTitre.trim(), fichier).subscribe({
      next: () => {
        this.ressourceTitre = '';
        this.recharger();
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  creerDevoir(): void {
    if (this.devoirForm.invalid) {
      this.devoirForm.markAllAsTouched();
      return;
    }
    const valeur = this.devoirForm.getRawValue();
    this.academic.creerDevoir(this.coursId, {
      titre: valeur.titre,
      consigne: valeur.consigne,
      dateLimite: new Date(valeur.dateLimite).toISOString(),
      bareme: valeur.bareme,
      autoriseRetard: valeur.autoriseRetard
    }).subscribe({
      next: () => {
        this.devoirForm.reset({ titre: '', consigne: '', dateLimite: '', bareme: 20, autoriseRetard: false });
        this.academic.devoirs(this.coursId).subscribe({ next: devoirs => this.devoirs.set(devoirs) });
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  inscrire(): void {
    this.avecPersonne(this.personneForm, personne => {
      this.academic.inscrire(this.coursId, personne).subscribe({
        next: () => this.message.set('Étudiant inscrit.'),
        error: erreur => this.erreur.set(messageApi(erreur))
      });
    });
  }

  publierNote(): void {
    if (this.noteForm.invalid) {
      this.noteForm.markAllAsTouched();
      return;
    }
    const valeur = this.noteForm.getRawValue();
    this.annuaire.chercher(valeur.email).subscribe({
      next: personne => {
        this.academic.saisirNote(this.coursId, {
          etudiantId: personne.publicId,
          valeur: valeur.valeur,
          bareme: valeur.bareme,
          appreciation: valeur.appreciation || null
        }).subscribe({
          next: note => this.academic.publierNote(note.publicId).subscribe({
            next: () => {
              this.message.set('Note publiée.');
              this.academic.notes(this.coursId).subscribe({ next: notes => this.notes.set(notes) });
            },
            error: erreur => this.erreur.set(messageApi(erreur))
          }),
          error: erreur => this.erreur.set(messageApi(erreur))
        });
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  private recharger(): void {
    this.academic.detail(this.coursId).subscribe({
      next: cours => this.cours.set(cours),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  private avecPersonne(form: { invalid: boolean; markAllAsTouched: () => void; getRawValue: () => { email: string } }, suite: (id: string) => void): void {
    if (form.invalid) {
      form.markAllAsTouched();
      return;
    }
    this.annuaire.chercher(form.getRawValue().email).subscribe({
      next: personne => suite(personne.publicId),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }
}
