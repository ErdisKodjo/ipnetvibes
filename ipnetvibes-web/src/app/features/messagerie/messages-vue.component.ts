import { DateCampusPipe } from '../../core/date-campus.pipe';
import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Conversation, Message } from '../../core/messagerie.service';
import { BoutonComponent } from '../../shared/ui/bouton.component';

@Component({
  selector: 'app-messages-vue',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [ReactiveFormsModule, DateCampusPipe, BoutonComponent],
  templateUrl: './messages-vue.component.html',
  styleUrl: './messages.css'
})
export class MessagesVueComponent {
  readonly canal = input<'direct' | 'repli'>('direct');
  readonly conversations = input<Conversation[]>([]);
  readonly messages = input<Message[]>([]);
  readonly ouverte = input<string | null>(null);
  readonly moi = input('');
  readonly ecrit = input(false);
  readonly erreur = input('');
  readonly messageInfo = input('');
  readonly signale = input<string | null>(null);
  readonly contact = input.required<FormGroup>();
  readonly groupe = input.required<FormGroup>();
  readonly motif = input.required<FormGroup>();
  readonly brouillon = input.required<FormGroup>();
  readonly demarrer = output<void>();
  readonly creerGroupe = output<void>();
  readonly ouvrir = output<Conversation>();
  readonly telecharger = output<Message>();
  readonly preparerSignalement = output<Message>();
  readonly signalerMessage = output<Message>();
  readonly choisirFichier = output<Event>();
  readonly envoyer = output<void>();
  readonly saisie = output<void>();

  titre(conversation: Conversation): string {
    return conversation.titre && conversation.titre.length > 0 ? conversation.titre : 'Conversation privée';
  }
}
