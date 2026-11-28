import { Routes } from '@angular/router';
import { administration, authGuard, horsParent, statistiques } from './core/auth.guard';
import { ConnexionComponent } from './features/auth/connexion.component';
import { CoqueComponent } from './features/coque/coque.component';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'connexion' },
  { path: 'connexion', component: ConnexionComponent },
  {
    path: 'inscription',
    loadComponent: () => import('./features/auth/inscription.component').then(module => module.InscriptionComponent)
  },
  {
    path: 'mot-de-passe',
    loadComponent: () => import('./features/auth/mot-de-passe.component').then(module => module.MotDePasseComponent)
  },
  {
    path: '',
    component: CoqueComponent,
    canActivate: [authGuard],
    children: [
      {
        path: 'accueil',
        loadComponent: () => import('./features/accueil/accueil.component').then(module => module.AccueilComponent)
      },
      {
        path: 'cours',
        canActivate: [horsParent],
        loadComponent: () => import('./features/academic/cours.component').then(module => module.CoursComponent)
      },
      {
        path: 'cours/:id',
        canActivate: [horsParent],
        loadComponent: () => import('./features/academic/cours-detail.component').then(module => module.CoursDetailComponent)
      },
      {
        path: 'quiz/:id',
        canActivate: [horsParent],
        loadComponent: () => import('./features/academic/quiz.component').then(module => module.QuizComponent)
      },
      {
        path: 'bulletin',
        loadComponent: () => import('./features/academic/bulletin.component').then(module => module.BulletinComponent)
      },
      {
        path: 'emploi',
        loadComponent: () => import('./features/academic/emploi.component').then(module => module.EmploiComponent)
      },
      {
        path: 'bibliotheque',
        loadComponent: () => import('./features/academic/bibliotheque.component').then(module => module.BibliothequeComponent)
      },
      {
        path: 'fil',
        canActivate: [horsParent],
        loadComponent: () => import('./features/social/fil.component').then(module => module.FilComponent)
      },
      {
        path: 'clubs',
        canActivate: [horsParent],
        loadComponent: () => import('./features/social/clubs.component').then(module => module.ClubsComponent)
      },
      {
        path: 'evenements',
        canActivate: [horsParent],
        loadComponent: () => import('./features/social/evenements.component').then(module => module.EvenementsComponent)
      },
      {
        path: 'messages',
        canActivate: [horsParent],
        loadComponent: () => import('./features/messagerie/messages.component').then(module => module.MessagesComponent)
      },
      {
        path: 'annuaire',
        canActivate: [horsParent],
        loadComponent: () => import('./features/annuaire/annuaire.component').then(module => module.AnnuaireComponent)
      },
      {
        path: 'recherche',
        loadComponent: () => import('./features/recherche/recherche.component').then(module => module.RechercheComponent)
      },
      {
        path: 'admin',
        canActivate: [administration],
        loadComponent: () => import('./features/admin/admin.component').then(module => module.AdminComponent)
      },
      {
        path: 'tableau',
        canActivate: [statistiques],
        loadComponent: () => import('./features/admin/tableau.component').then(module => module.TableauComponent)
      },
      {
        path: 'profil',
        loadComponent: () => import('./features/auth/profil.component').then(module => module.ProfilComponent)
      },
      {
        path: 'parametres',
        loadComponent: () => import('./features/parametres/parametres.component').then(module => module.ParametresComponent)
      },
      {
        path: 'notifications',
        loadComponent: () => import('./features/notifications/notifications.component').then(module => module.NotificationsComponent)
      }
    ]
  }
];
