import type { ReactNode } from 'react';
import type { ProductsStatus } from './productsContext';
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
  /** Disables editing while an order is being placed. */
  isLocked: boolean;
  onClose: () => void;
  onCheckout: () => void;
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

export interface QuantityInputProps {
  id: string;
  value: number;
  onChange: (next: number) => void;
}

export interface OrderItemsProps {
  order: OrderSummary;
  /** Show the total row under the list; off when a summary panel already shows it. */
  showTotal?: boolean;
  /** Available quantity reported by the server, keyed by product ID, for lines that are short. */
  stockWarnings?: Record<string, number>;
}

export interface ProductsStatusProps {
  status: ProductsStatus;
  onRetry: () => void;
}

export interface StoreHeroProps {
  /** When set, the call to action links to this path instead of the on-page catalog. */
  shopLink?: string;
}
