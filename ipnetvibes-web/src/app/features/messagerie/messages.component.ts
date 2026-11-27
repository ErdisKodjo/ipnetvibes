import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Subscription, forkJoin, interval } from 'rxjs';
import { Conversation, Message, MessagerieService, Signal } from '../../core/messagerie.service';
import { SessionService } from '../../core/session.service';
import { messageApi } from '../../core/message-api';
import { MessagesVueComponent } from './messages-vue.component';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-messages',
  standalone: true,
  imports: [MessagesVueComponent],
  templateUrl: './messages.component.html'
})
export class MessagesComponent {
  private readonly messagerie = inject(MessagerieService);
  private readonly session = inject(SessionService);
  private readonly fb = inject(FormBuilder);

  readonly conversations = signal<Conversation[]>([]);
  readonly messages = signal<Message[]>([]);
  readonly ouverte = signal<string | null>(null);
  readonly moi = signal('');
  readonly ecrit = signal(false);
  readonly erreur = signal('');
  readonly messageInfo = signal('');
  readonly canal = signal<'direct' | 'repli'>('direct');
  readonly signale = signal<string | null>(null);
  readonly contact = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]]
  });
  readonly groupe = this.fb.nonNullable.group({
    titre: ['', Validators.required],
    emails: ['', Validators.required]
  });
  readonly motif = this.fb.nonNullable.group({
    texte: ['', Validators.required]
  });
  readonly brouillon = this.fb.nonNullable.group({
    texte: ['']
  });
  fichier: File | null = null;
  private depuis = new Date().toISOString();
  private derniereSaisie = 0;
  private fluxOuvert = false;
  private repli: Subscription | null = null;
  private readonly arret = new AbortController();

  constructor() {
    inject(DestroyRef).onDestroy(() => {
      this.arret.abort();
      this.repli?.unsubscribe();
    });
    this.session.profil().subscribe({
      next: profil => this.moi.set(profil.publicId)
    });
    this.charger();
    this.brancher();
  }

  demarrer(): void {
    if (this.contact.invalid) {
      this.contact.markAllAsTouched();
      return;
    }
    this.erreur.set('');
    this.messagerie.chercher(this.contact.getRawValue().email).subscribe({
      next: personne => {
        if (personne.publicId === this.moi()) {
          this.erreur.set('Choisissez une autre personne.');
          return;
        }
        this.messagerie.ouvrir(personne.publicId).subscribe({
          next: conversation => {
            this.contact.reset({ email: '' });
            this.charger();
            this.ouvrir(conversation);
          },
          error: erreur => this.erreur.set(messageApi(erreur))
        });
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  creerGroupe(): void {
    if (this.groupe.invalid) {
      this.groupe.markAllAsTouched();
      return;
    }
    const valeur = this.groupe.getRawValue();
    const emails = [...new Set(valeur.emails.split(/[\s,;]+/).map(email => email.trim().toLowerCase()).filter(email => email.length > 0))];
    if (emails.length === 0) {
      this.erreur.set('Indiquez au moins un e-mail.');
      return;
    }
    this.erreur.set('');
    forkJoin(emails.map(email => this.messagerie.chercher(email))).subscribe({
      next: personnes => {
        const ids = [...new Set(personnes.map(personne => personne.publicId))].filter(id => id !== this.moi());
        if (ids.length === 0) {
          this.erreur.set('Ajoutez au moins une autre personne.');
          return;
        }
        this.messagerie.ouvrirGroupe(valeur.titre, ids).subscribe({
          next: conversation => {
            this.groupe.reset({ titre: '', emails: '' });
            this.charger();
            this.ouvrir(conversation);
          },
          error: erreur => this.erreur.set(messageApi(erreur))
        });
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  preparerSignalement(message: Message): void {
    this.signale.set(this.signale() === message.publicId ? null : message.publicId);
  }

  signalerMessage(message: Message): void {
    if (this.motif.invalid) {
      this.motif.markAllAsTouched();
      return;
    }
    this.messagerie.signaler(message.publicId, this.motif.getRawValue().texte).subscribe({
      next: () => {
        this.motif.reset({ texte: '' });
        this.signale.set(null);
        this.messageInfo.set('Signalement envoyé.');
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  ouvrir(conversation: Conversation): void {
    this.ouverte.set(conversation.publicId);
    this.ecrit.set(false);
    this.messagerie.lire(conversation.publicId).subscribe();
    this.lireMessages(conversation.publicId);
  }

  choisirFichier(evenement: Event): void {
    const entree = evenement.target as HTMLInputElement;
    this.fichier = entree.files && entree.files.length > 0 ? entree.files[0] : null;
  }

  envoyer(): void {
    const id = this.ouverte();
    const texte = this.brouillon.getRawValue().texte;
    if (!id || (texte.trim().length === 0 && !this.fichier)) {
      return;
    }
    this.messagerie.envoyer(id, texte, this.fichier).subscribe({
      next: () => {
        this.brouillon.reset({ texte: '' });
        this.fichier = null;
        this.lireMessages(id);
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  signaler(): void {
    const id = this.ouverte();
    const maintenant = Date.now();
    if (!id || maintenant - this.derniereSaisie < 3000) {
      return;
    }
    this.derniereSaisie = maintenant;
    this.messagerie.saisie(id).subscribe();
  }

  telecharger(message: Message): void {
    if (!message.nomFichier) {
      return;
    }
    this.messagerie.fichier(message.publicId).subscribe({
      next: blob => {
        const lien = document.createElement('a');
        lien.href = URL.createObjectURL(blob);
        lien.download = message.nomFichier ?? 'fichier';
        lien.click();
        URL.revokeObjectURL(lien.href);
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  private charger(): void {
    this.messagerie.conversations().subscribe({
      next: page => this.conversations.set(page.contenu),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  private lireMessages(id: string): void {
    this.messagerie.messages(id).subscribe({
      next: page => {
        if (this.ouverte() === id) {
          this.messages.set(page.contenu);
        }
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  private ecouter(): void {
    this.messagerie.signaux(this.depuis).subscribe({
      next: signaux => {
        signaux.forEach(signal => this.appliquer(signal));
        const id = this.ouverte();
        if (id) {
          this.messagerie.saisies(id).subscribe({
            next: liste => this.ecrit.set(liste.length > 0)
          });
        }
      }
    });
  }

  private brancher(): void {
    if (this.fluxOuvert || this.arret.signal.aborted) {
      return;
    }
    this.fluxOuvert = true;
    this.messagerie.flux(() => this.depuis, this.arret.signal).subscribe({
      next: signal => {
        this.canal.set('direct');
        this.repli?.unsubscribe();
        this.repli = null;
        this.appliquer(signal);
      },
      error: () => {
        this.fluxOuvert = false;
        this.basculer();
      },
      complete: () => {
        this.fluxOuvert = false;
        this.brancher();
      }
    });
  }

  private basculer(): void {
    if (this.arret.signal.aborted) {
      return;
    }
    this.canal.set('repli');
    if (!this.repli) {
      this.repli = interval(4000).subscribe(() => this.ecouter());
    }
    setTimeout(() => this.brancher(), 8000);
  }

  private appliquer(signal: Signal): void {
    if (signal.type === 'MESSAGE' && signal.horodatage) {
      this.depuis = signal.horodatage;
    }
    const id = this.ouverte();
    if (signal.type === 'MESSAGE') {
      this.charger();
      if (id && signal.conversationId === id) {
        this.lireMessages(id);
      }
    }
    if (signal.type === 'SAISIE' && id && signal.conversationId === id) {
      this.ecrit.set(true);
      setTimeout(() => this.ecrit.set(false), 5000);
    }
    if (signal.type === 'LECTURE' && id && signal.conversationId === id) {
      this.lireMessages(id);
    }
  }
}
