import type {
  CartItem,
  OrderConfirmation,
  OrderSummary,
  PaymentInfo,
  Product,
  ShippingInfo,
} from './types';

export interface PurchasePageProps {
  products: Product[];
  cart: CartItem[];
  onAddToCart: (productId: string, quantity: number) => void;
  onNext: () => void;
}

export interface PaymentEntryPageProps {
  value: PaymentInfo;
  onChange: (next: PaymentInfo) => void;
  onNext: () => void;
  onBack: () => void;
}

export interface ShippingEntryPageProps {
  value: ShippingInfo;
  onChange: (next: ShippingInfo) => void;
  onNext: () => void;
  onBack: () => void;
}

export interface ViewOrderPageProps {
  order: OrderSummary;
  payment: PaymentInfo;
  shipping: ShippingInfo;
  onConfirm: () => void;
  onBack: () => void;
}

export interface ViewConfirmationPageProps {
  confirmation: OrderConfirmation;
}
