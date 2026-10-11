import type { ReactNode } from 'react';
import type { CartItem, OrderSummary, Product } from './types';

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
  onAddToCart: (productId: string, quantity: number) => void;
}

export interface ProductCardProps {
  product: Product;
  onAddToCart: (productId: string, quantity: number) => void;
}

export interface QuantityInputProps {
  id: string;
  value: number;
  onChange: (next: number) => void;
}

export interface OrderItemsProps {
  order: OrderSummary;
}
