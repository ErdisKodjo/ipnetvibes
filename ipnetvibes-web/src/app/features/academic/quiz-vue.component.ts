import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { RouterLink } from '@angular/router';
import { BoutonComponent } from '../../shared/ui/bouton.component';
import { QuizDetail } from '../../core/academic.service';

@Component({
  selector: 'app-quiz-vue',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [RouterLink, BoutonComponent],
  templateUrl: './quiz-vue.component.html',
  styleUrl: './academic.css'
})
export class QuizVueComponent {
  readonly quiz = input<QuizDetail | null>(null);
  readonly erreur = input('');
  readonly score = input('');
  readonly reste = input(0);
  readonly etudiant = input(false);
  readonly choix = input<number[]>([]);
  readonly textes = input<string[]>([]);
  readonly paires = input<Record<string, string>[]>([]);
  readonly choisir = output<{ index: number; valeur: number }>();
  readonly ecrire = output<{ index: number; evenement: Event }>();
  readonly associer = output<{ index: number; gauche: string; evenement: Event }>();
  readonly soumettre = output<void>();

  temps(): string {
    const total = this.reste();
    const minutes = Math.floor(total / 60);
    const secondes = total % 60;
    return `${minutes}:${secondes.toString().padStart(2, '0')}`;
  }
}
