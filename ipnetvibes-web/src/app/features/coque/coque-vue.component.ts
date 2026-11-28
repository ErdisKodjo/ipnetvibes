import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { Annonce } from '../../core/admin.service';

@Component({
  selector: 'app-coque-vue',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, FormsModule],
  templateUrl: './coque-vue.component.html',
  styleUrl: './coque.component.css'
})
export class CoqueVueComponent {
  readonly nom = input('');
  readonly annee = input('');
  readonly nonLues = input(0);
  readonly parent = input(false);
  readonly staff = input(false);
  readonly administrateur = input(false);
  readonly bannieres = input<Annonce[]>([]);
  readonly sortir = output<void>();
  readonly fermerAnnonce = output<string>();
  /** A2 — terme du champ de recherche globale de l'en-tête. */
  terme = '';

  constructor(private readonly routeur: Router) {
  }

  /** A2 — mène à la page de résultats avec le terme saisi. */
  chercher(): void {
    const terme = this.terme.trim();
    if (terme.length >= 2) {
      this.routeur.navigate(['/recherche'], { queryParams: { q: terme } });
    }
  }
}
