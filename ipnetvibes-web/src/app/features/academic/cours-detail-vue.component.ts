import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { BoutonComponent } from '../../shared/ui/bouton.component';
import { DateCampusPipe } from '../../core/date-campus.pipe';
import {
  CoursDetail,
  Devoir,
  GroupeTravail,
  Note,
  QuestionForum,
  QuizResume,
  ReponseForum,
  Ressource
} from '../../core/academic.service';

@Component({
  selector: 'app-cours-detail-vue',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [RouterLink, DateCampusPipe, ReactiveFormsModule, BoutonComponent],
  templateUrl: './cours-detail-vue.component.html',
  styleUrl: './academic.css'
})
export class CoursDetailVueComponent {
  readonly cours = input<CoursDetail | null>(null);
  readonly devoirs = input<Devoir[]>([]);
  readonly notes = input<Note[]>([]);
  readonly quizs = input<QuizResume[]>([]);
  readonly groupes = input<GroupeTravail[]>([]);
  readonly questions = input<QuestionForum[]>([]);
  readonly reponses = input<Record<string, ReponseForum[]>>({});
  readonly questionOuverte = input<string | null>(null);
  readonly moi = input('');
  readonly moyenne = input<number | null>(null);
  readonly erreur = input('');
  readonly message = input('');
  readonly etudiant = input(false);
  readonly enseignant = input(false);
  readonly ressourceTitre = input('');
  readonly quizForm = input.required<FormGroup>();
  readonly chapitreForm = input.required<FormGroup>();
  readonly devoirForm = input.required<FormGroup>();
  readonly personneForm = input.required<FormGroup>();
  readonly groupeForm = input.required<FormGroup>();
  readonly questionForm = input.required<FormGroup>();
  readonly reponseForm = input.required<FormGroup>();
  readonly noteForm = input.required<FormGroup>();
  readonly telecharger = output<Ressource>();
  readonly titreRessource = output<Event>();
  readonly ajouterRessource = output<{ chapitreId: string; evenement: Event }>();
  readonly ajouterChapitre = output<void>();
  readonly deposer = output<{ devoir: Devoir; evenement: Event }>();
  readonly creerQuiz = output<void>();
  readonly creerDevoir = output<void>();
  readonly inscrire = output<void>();
  readonly publierNote = output<void>();
  readonly ajouterMembre = output<{ groupe: GroupeTravail; email: string }>();
  readonly quitter = output<GroupeTravail>();
  readonly creerGroupe = output<void>();
  readonly ouvrirQuestion = output<QuestionForum>();
  readonly repondre = output<QuestionForum>();
  readonly poserQuestion = output<void>();

  reponsesDe(id: string): ReponseForum[] {
    return this.reponses()[id] ?? [];
  }

  membre(groupe: GroupeTravail): boolean {
    return groupe.membres.some(item => item.publicId === this.moi());
  }

  typeQuiz(): string {
    return String(this.quizForm().get('type')?.value ?? '');
  }
}
