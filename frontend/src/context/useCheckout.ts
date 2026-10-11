import { createContext, useContext } from 'react';
import type { CheckoutContextValue } from '../models/checkoutContext';

export const CheckoutContext = createContext<CheckoutContextValue | null>(null);

export function useCheckout(): CheckoutContextValue {
  const value = useContext(CheckoutContext);
  if (!value) {
    throw new Error('useCheckout must be used within a CheckoutProvider');
  }
  return value;
}
