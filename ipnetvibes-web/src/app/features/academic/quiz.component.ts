import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute } from '@angular/router';
import { interval } from 'rxjs';
import { AcademicService, QuestionQuiz, QuizDetail } from '../../core/academic.service';
import { messageApi } from '../../core/message-api';
import { SessionService } from '../../core/session.service';
import { QuizVueComponent } from './quiz-vue.component';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-quiz',
  standalone: true,
  imports: [QuizVueComponent],
  templateUrl: './quiz.component.html'
})
export class QuizComponent {
  private readonly academic = inject(AcademicService);
  private readonly route = inject(ActivatedRoute);
  private readonly session = inject(SessionService);

  readonly quiz = signal<QuizDetail | null>(null);
  readonly erreur = signal('');
  readonly score = signal<string>('');
  readonly reste = signal(0);
  readonly etudiant = this.session.lire()?.role === 'ETUDIANT';
  readonly choix = signal<number[]>([]);
  readonly textes = signal<string[]>([]);
  readonly paires = signal<Record<string, string>[]>([]);

  constructor() {
    const destruction = inject(DestroyRef);
    const id = this.route.snapshot.paramMap.get('id') ?? '';
    this.academic.consulterQuiz(id).subscribe({
      next: quiz => {
        this.quiz.set(quiz);
        this.choix.set(quiz.questions.map(() => 0));
        this.textes.set(quiz.questions.map(() => ''));
        this.paires.set(quiz.questions.map(() => ({})));
        this.reste.set(quiz.dureeMin * 60);
        interval(1000).pipe(takeUntilDestroyed(destruction)).subscribe(() => {
          if (this.score() || this.reste() <= 0) {
            return;
          }
          this.reste.update(valeur => valeur - 1);
          if (this.reste() === 0 && this.etudiant) {
            this.soumettre();
          }
        });
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  choisir(index: number, valeur: number): void {
    this.choix.update(liste => liste.map((item, i) => i === index ? valeur : item));
  }

  ecrire(index: number, evenement: Event): void {
    const valeur = (evenement.target as HTMLInputElement).value;
    this.textes.update(liste => liste.map((item, i) => i === index ? valeur : item));
  }

  associer(index: number, gauche: string, evenement: Event): void {
    const droite = (evenement.target as HTMLSelectElement).value;
    this.paires.update(liste => liste.map((item, i) => i === index ? { ...item, [gauche]: droite } : item));
  }

  soumettre(): void {
    const quiz = this.quiz();
    if (!quiz || this.score()) {
      return;
    }
    const reponses = quiz.questions.map((question, index) => this.reponse(question, index));
    this.academic.soumettreQuiz(quiz.publicId, reponses).subscribe({
      next: resultat => this.score.set(`${resultat.score} · ${resultat.statut}`),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  private reponse(question: QuestionQuiz, index: number): unknown {
    if (question.type === 'QCM') {
      return { index: this.choix()[index] ?? 0 };
    }
    if (question.type === 'ASSOCIATION') {
      const saisies = this.paires()[index] ?? {};
      const paires = (question.propositions.gauches ?? []).map(gauche => ({ gauche, droite: saisies[gauche] ?? '' }));
      return { paires };
    }
    return { texte: this.textes()[index] ?? '' };
  }
}
