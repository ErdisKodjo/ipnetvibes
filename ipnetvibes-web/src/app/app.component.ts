import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { RetourService } from './core/retour.service';
import { ThemeService } from './core/theme.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
  private readonly retour = inject(RetourService);
  /** Instancié ici pour appliquer le thème mémorisé dès le démarrage. */
  readonly theme = inject(ThemeService);
  readonly message = this.retour.message;
  readonly ecritures = this.retour.ecritures;
}
