import { createContext, useContext } from 'react';
import type { ProductsContextValue } from '../models/productsContext';

export const ProductsContext = createContext<ProductsContextValue | null>(null);

export function useProducts(): ProductsContextValue {
  const value = useContext(ProductsContext);
  if (!value) {
    throw new Error('useProducts must be used within a ProductsProvider');
  }
  return value;
}
