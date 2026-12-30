import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from './api';

interface Message {
  from: 'user' | 'agent';
  text: string;
}

@Component({
  selector: 'app-chat',
  imports: [FormsModule],
  template: `
    <h1>Assistant</h1>
    <div class="messages" aria-live="polite">
      @for (message of messages(); track $index) {
        <p class="message" [class.user]="message.from === 'user'">{{ message.text }}</p>
      } @empty {
        <p>Exemple : quelles sont les factures d'Amine ?</p>
      }
      @if (waiting()) { <p>...</p> }
    </div>
    <form class="chat" (ngSubmit)="send()">
      <input name="text" [(ngModel)]="text" placeholder="Votre message" aria-label="Votre message" autocomplete="off">
      <button [disabled]="waiting() || !text.trim()">Envoyer</button>
    </form>
  `,
})
export class Chat {
  private readonly api = inject(Api);
  private readonly conversationId = crypto.randomUUID();
  readonly messages = signal<Message[]>([]);
  readonly waiting = signal(false);
  text = '';

  send(): void {
    const text = this.text.trim();
    if (!text || this.waiting()) {
      return;
    }
    this.text = '';
    this.add('user', text);
    this.waiting.set(true);
    this.api.chat(this.conversationId, text).subscribe({
      next: reply => this.receive(reply),
      error: () => this.receive("L'assistant ne répond pas pour le moment."),
    });
  }

  private receive(text: string): void {
    this.waiting.set(false);
    this.add('agent', text);
  }

  private add(from: Message['from'], text: string): void {
    this.messages.update(messages => [...messages, { from, text }]);
  }
}
