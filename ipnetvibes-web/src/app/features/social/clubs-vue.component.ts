import { DateCampusPipe } from '../../core/date-campus.pipe';
import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Club, PublicationClub } from '../../core/social.service';
import { BoutonComponent } from '../../shared/ui/bouton.component';

@Component({
  selector: 'app-clubs-vue',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [ReactiveFormsModule, DateCampusPipe, BoutonComponent],
  templateUrl: './clubs-vue.component.html',
  styleUrl: './social.css'
})
export class ClubsVueComponent {
  readonly message = input('');
  readonly erreur = input('');
  readonly clubs = input<Club[]>([]);
  readonly publications = input<Record<string, PublicationClub[]>>({});
  readonly ouvert = input<string | null>(null);
  readonly creation = input.required<FormGroup>();
  readonly messageClub = input.required<FormGroup>();
  readonly creer = output<void>();
  readonly ouvrir = output<Club>();
  readonly adherer = output<Club>();
  readonly quitter = output<Club>();
  readonly publier = output<Club>();
  readonly inviter = output<{ club: Club; email: string }>();

  publicationsDe(id: string): PublicationClub[] {
    return this.publications()[id] ?? [];
  }
}
