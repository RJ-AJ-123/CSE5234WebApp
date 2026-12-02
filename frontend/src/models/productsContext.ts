import type { Category, Product } from './types';

export type ProductsStatus = 'loading' | 'ready' | 'error';

export interface ProductsContextValue {
  products: Product[];
  /** Distinct categories of the loaded products, in catalog order. */
  categories: Category[];
  status: ProductsStatus;
  refresh: () => void;
  retry: () => void;
}
