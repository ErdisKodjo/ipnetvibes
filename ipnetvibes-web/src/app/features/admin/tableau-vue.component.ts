import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { Tableau } from '../../core/admin.service';

@Component({
  selector: 'app-tableau-vue',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  templateUrl: './tableau-vue.component.html',
  styleUrl: './tableau.css'
})
export class TableauVueComponent {
  readonly administrateur = input(false);
  readonly erreur = input('');
  readonly chiffres = input<Tableau | null>(null);
}
