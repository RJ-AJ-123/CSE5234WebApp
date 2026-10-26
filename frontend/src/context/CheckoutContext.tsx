import { useState, type ReactNode } from 'react';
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
  addressLine1: '',
  addressLine2: '',
  city: '',
  state: '',
  zip: '',
};

function CheckoutProvider({ children }: { children: ReactNode }) {
  const { products } = useProducts();
  const [cart, setCart] = useState<CartItem[]>([]);
  const [payment, setPayment] = useState<PaymentInfo>(EMPTY_PAYMENT);
  const [shipping, setShipping] = useState<ShippingInfo>(EMPTY_SHIPPING);
  const [confirmation, setConfirmation] = useState<OrderConfirmation | null>(
    null,
  );

  const addToCart = (productId: string, quantity: number) => {
    if (quantity <= 0) return;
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
    setCart((prev) => prev.filter((item) => item.productId !== productId));
  };

  const setCartQuantity = (productId: string, quantity: number) => {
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

  const confirmOrder = () => {
    setConfirmation({
      confirmationNumber: 'CONF-0001',
      order: buildOrderSummary(cart, products),
    });
    setCart([]);
  };

  const value: CheckoutContextValue = {
    cart,
    payment,
    shipping,
    confirmation,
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
