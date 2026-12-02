import { useEffect, useState, type ReactNode } from 'react';
import { getAllProducts } from '../api/inventory';
import type { ProductsContextValue, ProductsStatus } from '../models/productsContext';
import type { Category, Product } from '../models/types';
import { ProductsContext } from './useProducts';

/** Shares the catalog and reloads it after checkout or an explicit retry. */
function ProductsProvider({ children }: { children: ReactNode }) {
  const [products, setProducts] = useState<Product[]>([]);
  const [status, setStatus] = useState<ProductsStatus>('loading');
  const [attempt, setAttempt] = useState(0);

  useEffect(() => {
    // Ignore a response that arrives after this effect was cleaned up.
    let ignore = false;
    getAllProducts()
      .then((items) => {
        if (ignore) return;
        setProducts(items);
        setStatus('ready');
      })
      .catch((error: unknown) => {
        if (ignore) return;
        console.error('Failed to load products', error);
        setStatus('error');
      });
    return () => {
      ignore = true;
    };
  }, [attempt]);

  const refresh = () => {
    setStatus('loading');
    setAttempt((count) => count + 1);
  };

  const categories: Category[] = [];
  for (const product of products) {
    if (product.categoryId && !categories.some((category) => category.id === product.categoryId)) {
      categories.push({ id: product.categoryId, name: product.categoryName });
    }
  }

  const value: ProductsContextValue = { products, categories, status, refresh, retry: refresh };

  return (
    <ProductsContext.Provider value={value}>{children}</ProductsContext.Provider>
  );
}

export default ProductsProvider;
