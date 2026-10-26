import { useEffect, useState, type ReactNode } from 'react';
import { getAllProducts } from '../api/inventory';
import type { ProductsContextValue, ProductsStatus } from '../models/productsContext';
import type { Product } from '../models/types';
import { ProductsContext } from './useProducts';

/** Loads the catalog from the inventory service once and shares it with the app. */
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

  const retry = () => {
    setStatus('loading');
    setAttempt((count) => count + 1);
  };

  const value: ProductsContextValue = { products, status, retry };

  return (
    <ProductsContext.Provider value={value}>{children}</ProductsContext.Provider>
  );
}

export default ProductsProvider;
