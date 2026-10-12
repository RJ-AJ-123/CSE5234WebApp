import type { ReactNode } from 'react';
import type { OrderSummary, Product } from './types';

export interface CartTriggerProps {
  itemCount: number;
  isOpen: boolean;
  onOpen: () => void;
}

export interface CartPanelProps {
  order: OrderSummary;
  isOpen: boolean;
  onSetQuantity: (productId: string, quantity: number) => void;
  onRemove: (productId: string) => void;
  onClose: () => void;
  onCheckout: () => void;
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
