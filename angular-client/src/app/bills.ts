import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from './api';
import { BillDetails, BillSummary, Customer, Product } from './models';

@Component({
  selector: 'app-bills',
  imports: [DatePipe, DecimalPipe, FormsModule],
  template: `
    <h1>Factures</h1>

    <h2>Nouvelle facture</h2>
    <form (ngSubmit)="create()">
      <select name="customer" [(ngModel)]="customerId" aria-label="Client">
        <option [ngValue]="null">Client...</option>
        @for (customer of customers(); track customer.id) {
          <option [ngValue]="customer.id">{{ customer.name }}</option>
        }
      </select>
      @for (product of products(); track product.id) {
        <label>
          {{ product.name }}
          <input type="number" min="0" style="width: 4rem" [name]="'q-' + product.id" [(ngModel)]="quantities[product.id]">
        </label>
      }
      <button>Créer</button>
    </form>
    @if (error()) { <p class="error">{{ error() }}</p> }

    <table>
      <thead><tr><th>N°</th><th>Date</th><th>Total (MAD)</th><th></th></tr></thead>
      <tbody>
        @for (bill of bills(); track bill.id) {
          <tr>
            <td>{{ bill.id }}</td>
            <td>{{ bill.billingDate | date: 'dd/MM/yyyy HH:mm' }}</td>
            <td>{{ bill.total | number: '1.2-2' }}</td>
            <td><button type="button" (click)="show(bill.id)">Détail</button></td>
          </tr>
        } @empty {
          <tr><td colspan="4">Aucune facture</td></tr>
        }
      </tbody>
    </table>

    @if (selected(); as bill) {
      <h2>Facture {{ bill.id }} : {{ bill.customer.name }}</h2>
      <table>
        <thead><tr><th>Produit</th><th>Quantité</th><th>Prix</th><th>Montant</th></tr></thead>
        <tbody>
          @for (item of bill.items; track item.productId) {
            <tr>
              <td>{{ item.productName }}</td>
              <td>{{ item.quantity }}</td>
              <td>{{ item.unitPrice | number: '1.2-2' }}</td>
              <td>{{ item.amount | number: '1.2-2' }}</td>
            </tr>
          }
        </tbody>
      </table>
    }
  `,
})
export class Bills {
  private readonly api = inject(Api);
  readonly bills = signal<BillSummary[]>([]);
  readonly customers = signal<Customer[]>([]);
  readonly products = signal<Product[]>([]);
  readonly selected = signal<BillDetails | null>(null);
  readonly error = signal('');
  customerId: number | null = null;
  quantities: Record<string, number> = {};

  constructor() {
    const failed = () => this.error.set('Impossible de charger les données.');
    this.api.customers().subscribe({ next: customers => this.customers.set(customers), error: failed });
    this.api.products().subscribe({ next: products => this.products.set(products), error: failed });
    this.load();
  }

  create(): void {
    const items = Object.entries(this.quantities)
      .filter(([, quantity]) => quantity > 0)
      .map(([productId, quantity]) => ({ productId, quantity }));
    if (this.customerId === null || items.length === 0) {
      this.error.set('Choisissez un client et au moins un produit.');
      return;
    }
    this.api.createBill({ customerId: this.customerId, items }).subscribe({
      next: bill => {
        this.selected.set(bill);
        this.quantities = {};
        this.load();
      },
      error: () => this.error.set("La facture n'a pas été créée."),
    });
  }

  show(id: number): void {
    this.api.bill(id).subscribe({
      next: bill => this.selected.set(bill),
      error: () => this.error.set('Impossible de charger la facture.'),
    });
  }

  private load(): void {
    this.api.bills().subscribe({
      next: bills => {
        this.bills.set(bills);
        this.error.set('');
      },
      error: () => this.error.set('Impossible de charger les factures.'),
    });
  }
}
