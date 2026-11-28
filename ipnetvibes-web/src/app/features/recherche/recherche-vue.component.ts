import { DateCampusPipe } from '../../core/date-campus.pipe';
import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ResultatRecherche } from '../../core/recherche.service';

@Component({
  selector: 'app-recherche-vue',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [RouterLink, DateCampusPipe],
  templateUrl: './recherche-vue.component.html',
  styleUrl: '../social/social.css'
})
export class RechercheVueComponent {
  readonly terme = input('');
  readonly enCours = input(false);
  readonly resultat = input<ResultatRecherche | null>(null);
  readonly erreur = input('');
}
