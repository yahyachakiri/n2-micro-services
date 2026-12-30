import { DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from './api';
import { Product } from './models';

@Component({
  selector: 'app-products',
  imports: [DecimalPipe, FormsModule],
  template: `
    <h1>Produits</h1>
    <form (ngSubmit)="add()">
      <input name="name" [(ngModel)]="name" placeholder="Nom" aria-label="Nom" required>
      <input name="price" [(ngModel)]="price" type="number" min="0" step="0.01" aria-label="Prix en MAD" required>
      <input name="quantity" [(ngModel)]="quantity" type="number" min="0" aria-label="Quantité" required>
      <button [disabled]="!name || price < 0 || quantity < 0">Ajouter</button>
    </form>
    @if (error()) { <p class="error">{{ error() }}</p> }
    <table>
      <thead><tr><th>Nom</th><th>Prix (MAD)</th><th>Stock</th></tr></thead>
      <tbody>
        @for (product of products(); track product.id) {
          <tr><td>{{ product.name }}</td><td>{{ product.price | number: '1.2-2' }}</td><td>{{ product.quantity }}</td></tr>
        }
      </tbody>
    </table>
  `,
})
export class Products {
  private readonly api = inject(Api);
  readonly products = signal<Product[]>([]);
  readonly error = signal('');
  name = '';
  price = 0;
  quantity = 1;

  constructor() {
    this.load();
  }

  add(): void {
    this.api.addProduct({ name: this.name, price: this.price, quantity: this.quantity }).subscribe({
      next: () => {
        this.name = '';
        this.load();
      },
      error: () => this.error.set("Le produit n'a pas été ajouté."),
    });
  }

  private load(): void {
    this.api.products().subscribe({
      next: products => {
        this.products.set(products);
        this.error.set('');
      },
      error: () => this.error.set('Impossible de charger les produits.'),
    });
  }
}
