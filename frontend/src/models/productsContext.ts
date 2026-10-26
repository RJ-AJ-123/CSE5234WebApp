import type { Product } from './types';

export type ProductsStatus = 'loading' | 'ready' | 'error';

export interface ProductsContextValue {
  products: Product[];
  status: ProductsStatus;
  retry: () => void;
}
