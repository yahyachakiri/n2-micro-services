import { Routes } from '@angular/router';
import { Bills } from './bills';
import { Chat } from './chat';
import { Customers } from './customers';
import { Products } from './products';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'customers' },
  { path: 'customers', component: Customers },
  { path: 'products', component: Products },
  { path: 'bills', component: Bills },
  { path: 'chat', component: Chat },
];
