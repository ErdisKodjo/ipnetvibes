import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Annonce } from '../../core/admin.service';

@Component({
  selector: 'app-coque-vue',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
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
}
