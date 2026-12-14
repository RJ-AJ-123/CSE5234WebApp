export interface Category {
  id: string;
  name: string;
}

export interface Product {
  id: string;
  name: string;
  price: number;
  categoryId: string;
  categoryName: string;
  description: string;
  imageUrl?: string;
  /** Stock reported by the inventory service. */
  availableQuantity?: number;
}

export interface CartItem {
  productId: string;
  quantity: number;
}

export interface PaymentInfo {
  cardNumber: string;
  expirationDate: string;
  cvvCode: string;
  cardHolderName: string;
}

export interface ShippingInfo {
  name: string;
  /** Customer contact email (synthetic in this demo store). */
  email: string;
  addressLine1: string;
  addressLine2: string;
  city: string;
  state: string;
  zip: string;
}

export interface OrderLine {
  productId: string;
  name: string;
  imageUrl?: string;
  unitPrice: number;
  quantity: number;
  lineTotal: number;
}

export interface OrderSummary {
  lines: OrderLine[];
  totalCost: number;
}

export interface OrderConfirmation {
  confirmationNumber: string;
  order: OrderSummary;
}
