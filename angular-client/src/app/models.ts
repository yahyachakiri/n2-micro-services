export interface Customer {
  id: number;
  name: string;
  email: string;
}

export interface Product {
  id: string;
  name: string;
  price: number;
  quantity: number;
}

export interface BillSummary {
  id: number;
  billingDate: string;
  customerId: number;
  total: number;
}

export interface BillDetails {
  id: number;
  billingDate: string;
  customer: Customer;
  items: { productId: string; productName: string; quantity: number; unitPrice: number; amount: number }[];
  total: number;
}

export interface BillRequest {
  customerId: number;
  items: { productId: string; quantity: number }[];
}
