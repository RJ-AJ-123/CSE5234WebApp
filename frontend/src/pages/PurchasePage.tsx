import { Link, useSearchParams } from 'react-router-dom';
import ProductList from '../components/purchase/ProductList';
import ProductPagination from '../components/purchase/ProductPagination';
import ProductsStatusMessage from '../components/purchase/ProductsStatusMessage';
import StoreHero from '../components/purchase/StoreHero';
import { useProducts } from '../context/useProducts';
import { CATEGORIES } from '../data/categories';
import { PATHS } from '../router/paths';

function PurchasePage() {
  const [searchParams] = useSearchParams();
  const { products: allProducts, status, retry } = useProducts();
  const query = searchParams.get('q')?.trim() ?? '';
  // An unknown category falls back to showing every product.
  const category = CATEGORIES.find((c) => c.id === searchParams.get('category'));

  let products = allProducts;
  let eyebrow = 'All products';
  if (query) {
    // Search covers every product, matching its name or category name.
    const needle = query.toLowerCase();
    products = allProducts.filter((product) => {
      const categoryName = CATEGORIES.find((c) => c.id === product.categoryId)?.name ?? '';
      return `${product.name} ${categoryName}`.toLowerCase().includes(needle);
    });
    eyebrow = `Results for "${query}"`;
  } else if (category) {
    products = allProducts.filter((product) => product.categoryId === category.id);
    eyebrow = category.name;
  }

  return (
    <main className="purchase-page">
      <StoreHero />
      <header className="purchase-heading">
        <div>
          <p className="purchase-eyebrow">{eyebrow}</p>
          <h1>THE SHELF</h1>
        </div>
        {status === 'ready' && (
          <p className="purchase-product-count">
            {products.length} {products.length === 1 ? 'product' : 'products'}
          </p>
        )}
      </header>
      {status !== 'ready' ? (
        <ProductsStatusMessage status={status} onRetry={retry} />
      ) : products.length > 0 ? (
        <>
          <ProductList products={products} />
          <ProductPagination />
        </>
      ) : (
        <div className="purchase-empty">
          <p>{query ? <>No products match &ldquo;{query}&rdquo;.</> : 'No products in this category yet.'}</p>
          <Link to={PATHS.purchase}>Show all products</Link>
        </div>
      )}
    </main>
  );
}

export default PurchasePage;
