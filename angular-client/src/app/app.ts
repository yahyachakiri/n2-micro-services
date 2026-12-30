import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <nav>
      <a routerLink="/customers" routerLinkActive="active">Clients</a>
      <a routerLink="/products" routerLinkActive="active">Produits</a>
      <a routerLink="/bills" routerLinkActive="active">Factures</a>
      <a routerLink="/chat" routerLinkActive="active">Assistant</a>
    </nav>
    <main><router-outlet /></main>
  `,
})
export class App {}
