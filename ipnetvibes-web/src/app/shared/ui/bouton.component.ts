import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';

@Component({
  selector: 'app-bouton',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  templateUrl: './bouton.component.html',
  styleUrl: './bouton.component.css'
})
export class BoutonComponent {
  readonly type = input<'button' | 'submit'>('submit');
  readonly desactive = input(false);
  readonly variante = input<'orange' | 'marine'>();

  apparence(): 'orange' | 'marine' {
    return this.variante() ?? (this.type() === 'button' ? 'marine' : 'orange');
  }
}
