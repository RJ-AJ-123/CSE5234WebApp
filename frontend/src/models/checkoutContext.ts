import type { OrderResult } from '../api/order';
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
  /** True while an order request is in flight; the cart is locked meanwhile. */
  isPlacingOrder: boolean;
  addToCart: (productId: string, quantity: number) => void;
  setCartQuantity: (productId: string, quantity: number) => void;
  removeCartItem: (productId: string) => void;
  setPayment: (next: PaymentInfo) => void;
  setShipping: (next: ShippingInfo) => void;
  /** Sends the order to the order-processing service; the cart is cleared only on success. */
  confirmOrder: () => Promise<OrderResult>;
}
