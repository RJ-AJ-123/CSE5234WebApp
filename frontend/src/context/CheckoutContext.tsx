import { useRef, useState, type ReactNode } from 'react';
import { placeOrder, type OrderResult } from '../api/order';
import type { CheckoutContextValue } from '../models/checkoutContext';
import type {
  CartItem,
  OrderConfirmation,
  PaymentInfo,
  ShippingInfo,
} from '../models/types';
import { buildOrderSummary } from '../utils/orderPricing';
import { CheckoutContext } from './useCheckout';
import { useProducts } from './useProducts';

const EMPTY_PAYMENT: PaymentInfo = {
  cardNumber: '',
  expirationDate: '',
  cvvCode: '',
  cardHolderName: '',
};

const EMPTY_SHIPPING: ShippingInfo = {
  name: '',
  email: '',
  addressLine1: '',
  addressLine2: '',
  city: '',
  state: '',
  zip: '',
};

function CheckoutProvider({ children }: { children: ReactNode }) {
  const { products, refresh } = useProducts();
  const [cart, setCart] = useState<CartItem[]>([]);
  const [payment, setPayment] = useState<PaymentInfo>(EMPTY_PAYMENT);
  const [shipping, setShipping] = useState<ShippingInfo>(EMPTY_SHIPPING);
  const [confirmation, setConfirmation] = useState<OrderConfirmation | null>(
    null,
  );
  const [isPlacingOrder, setIsPlacingOrder] = useState(false);
  // A ref, not state, so a second call in the same tick is also blocked.
  const placingRef = useRef(false);

  const addToCart = (productId: string, quantity: number) => {
    if (quantity <= 0 || placingRef.current) return;
    setCart((prev) => {
      const existing = prev.find((item) => item.productId === productId);
      if (existing) {
        return prev.map((item) =>
          item.productId === productId
            ? { ...item, quantity: item.quantity + quantity }
            : item,
        );
      }
      return [...prev, { productId, quantity }];
    });
  };

  const removeCartItem = (productId: string) => {
    if (placingRef.current) return;
    setCart((prev) => prev.filter((item) => item.productId !== productId));
  };

  const setCartQuantity = (productId: string, quantity: number) => {
    if (placingRef.current) return;
    if (quantity <= 0) {
      removeCartItem(productId);
      return;
    }
    setCart((prev) =>
      prev.map((item) =>
        item.productId === productId ? { ...item, quantity } : item,
      ),
    );
  };

  const confirmOrder = async (): Promise<OrderResult> => {
    if (placingRef.current) {
      return { kind: 'error', message: 'Your order is already being placed.' };
    }
    placingRef.current = true;
    setIsPlacingOrder(true);
    try {
      const result = await placeOrder({ items: cart, payment, shipping });
      if (result.kind === 'confirmed') {
        setConfirmation({
          confirmationNumber: result.confirmationNumber,
          order: buildOrderSummary(cart, products),
        });
        // Safe to clear: the cart could not change while the order was in flight.
        setCart([]);
      }
      if (result.kind === 'confirmed' || result.kind === 'insufficientStock') {
        // Fetch authoritative stock. A catalog failure must not turn a confirmed order into a failure.
        refresh();
      }
      return result;
    } finally {
      placingRef.current = false;
      setIsPlacingOrder(false);
    }
  };

  const value: CheckoutContextValue = {
    cart,
    payment,
    shipping,
    confirmation,
    isPlacingOrder,
    addToCart,
    setCartQuantity,
    removeCartItem,
    setPayment,
    setShipping,
    confirmOrder,
  };

  return (
    <CheckoutContext.Provider value={value}>{children}</CheckoutContext.Provider>
  );
}

export default CheckoutProvider;
