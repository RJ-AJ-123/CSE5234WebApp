import type {
  CartItem,
  OrderConfirmation,
  PaymentInfo,
  ShippingInfo,
} from './types';

export interface CheckoutContextValue {
  cart: CartItem[];
  payment: PaymentInfo;
  shipping: ShippingInfo;
  confirmation: OrderConfirmation | null;
  addToCart: (productId: string, quantity: number) => void;
  setCartQuantity: (productId: string, quantity: number) => void;
  removeCartItem: (productId: string) => void;
  setPayment: (next: PaymentInfo) => void;
  setShipping: (next: ShippingInfo) => void;
  confirmOrder: () => void;
}
