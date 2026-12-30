import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { BillDetails, BillRequest, BillSummary, Customer, Product } from './models';

/** Tous les appels passent par la gateway. */
const GATEWAY = 'http://localhost:8888';
const CUSTOMERS = GATEWAY + '/customer-service/api/customers';
const PRODUCTS = GATEWAY + '/inventory-service/api/products';
const BILLS = GATEWAY + '/billing-service/api/bills';
const CHAT = GATEWAY + '/ai-agent-service/api/chat';

@Injectable({ providedIn: 'root' })
export class Api {
  private readonly http = inject(HttpClient);

  // Spring Data REST place les listes dans _embedded
  customers(): Observable<Customer[]> {
    return this.http
      .get<{ _embedded: { customers: Customer[] } }>(CUSTOMERS, { params: { size: 100 } })
      .pipe(map(page => page._embedded.customers));
  }

  addCustomer(customer: Omit<Customer, 'id'>): Observable<Customer> {
    return this.http.post<Customer>(CUSTOMERS, customer);
  }

  products(): Observable<Product[]> {
    return this.http
      .get<{ _embedded: { products: Product[] } }>(PRODUCTS, { params: { size: 100 } })
      .pipe(map(page => page._embedded.products));
  }

  addProduct(product: Omit<Product, 'id'>): Observable<Product> {
    return this.http.post<Product>(PRODUCTS, product);
  }

  bills(): Observable<BillSummary[]> {
    return this.http.get<BillSummary[]>(BILLS);
  }

  bill(id: number): Observable<BillDetails> {
    return this.http.get<BillDetails>(BILLS + '/' + id);
  }

  createBill(request: BillRequest): Observable<BillDetails> {
    return this.http.post<BillDetails>(BILLS, request);
  }

  chat(conversationId: string, message: string): Observable<string> {
    return this.http
      .post<{ reply: string }>(CHAT, { conversationId, message })
      .pipe(map(response => response.reply));
  }
}
