import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged } from 'rxjs/operators';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RechercheService, ResultatRecherche } from '../../core/recherche.service';
import { messageApi } from '../../core/message-api';
import { RechercheVueComponent } from './recherche-vue.component';

/**
 * A2 — recherche globale du campus : publications du fil, clubs,
 * événements publiés à venir et questions de forum des cours suivis,
 * toujours dans les cercles du membre.
 */
@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-recherche',
  standalone: true,
  imports: [RechercheVueComponent],
  templateUrl: './recherche.component.html'
})
export class RechercheComponent {
  private readonly recherche = inject(RechercheService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  readonly terme = signal('');
  readonly enCours = signal(false);
  readonly resultat = signal<ResultatRecherche | null>(null);
  readonly erreur = signal('');
  private readonly saisie = new Subject<string>();

  constructor() {
    // Terme initial depuis l'URL (/recherche?q=...)
    const initial = this.route.snapshot.queryParamMap.get('q') ?? '';
    if (initial) {
      this.terme.set(initial);
      this.lancer(initial);
    }
    this.saisie.pipe(debounceTime(300), distinctUntilChanged(), takeUntilDestroyed())
      .subscribe(terme => {
        if (terme.trim().length >= 2) {
          this.router.navigate([], { queryParams: { q: terme }, queryParamsHandling: 'merge' });
          this.lancer(terme);
        }
      });
  }

  saisir(valeur: string): void {
    this.terme.set(valeur);
    this.saisie.next(valeur);
  }

  private lancer(terme: string): void {
    this.enCours.set(true);
    this.erreur.set('');
    this.recherche.chercher(terme.trim()).subscribe({
      next: resultat => {
        this.resultat.set(resultat);
        this.enCours.set(false);
      },
      error: erreur => {
        this.erreur.set(messageApi(erreur));
        this.enCours.set(false);
      }
    });
  }
}
