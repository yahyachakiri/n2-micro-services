import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from './api';
import { Customer } from './models';

@Component({
  selector: 'app-customers',
  imports: [FormsModule],
  template: `
    <h1>Clients</h1>
    <form (ngSubmit)="add()">
      <input name="name" [(ngModel)]="name" placeholder="Nom" aria-label="Nom" required>
      <input name="email" [(ngModel)]="email" type="email" placeholder="Email" aria-label="Email" required>
      <button [disabled]="!name || !email">Ajouter</button>
    </form>
    @if (error()) { <p class="error">{{ error() }}</p> }
    <table>
      <thead><tr><th>Id</th><th>Nom</th><th>Email</th></tr></thead>
      <tbody>
        @for (customer of customers(); track customer.id) {
          <tr><td>{{ customer.id }}</td><td>{{ customer.name }}</td><td>{{ customer.email }}</td></tr>
        }
      </tbody>
    </table>
  `,
})
export class Customers {
  private readonly api = inject(Api);
  readonly customers = signal<Customer[]>([]);
  readonly error = signal('');
  name = '';
  email = '';

  constructor() {
    this.load();
  }

  add(): void {
    this.api.addCustomer({ name: this.name, email: this.email }).subscribe({
      next: () => {
        this.name = '';
        this.email = '';
        this.load();
      },
      error: () => this.error.set("Le client n'a pas été ajouté. L'email est peut-être déjà utilisé."),
    });
  }

  private load(): void {
    this.api.customers().subscribe({
      next: customers => {
        this.customers.set(customers);
        this.error.set('');
      },
      error: () => this.error.set('Impossible de charger les clients.'),
    });
  }
}
