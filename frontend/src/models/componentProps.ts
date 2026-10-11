import type { ReactNode } from 'react';
import type { CartItem, Product } from './types';

export interface CartWidgetProps {
  cart: CartItem[];
  products: Product[];
  onSetQuantity: (productId: string, quantity: number) => void;
  onRemove: (productId: string) => void;
}

export interface AppLayoutProps {
  children: ReactNode;
}

export interface ProductListProps {
  products: Product[];
}

export interface ProductCardProps {
  product: Product;
}
