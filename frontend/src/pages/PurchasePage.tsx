import { Link, useSearchParams } from 'react-router-dom';
import ProductList from '../components/purchase/ProductList';
import ProductPagination from '../components/purchase/ProductPagination';
import ProductsStatusMessage from '../components/purchase/ProductsStatusMessage';
import StoreHero from '../components/purchase/StoreHero';
import { useProducts } from '../context/useProducts';
import { PATHS } from '../router/paths';

function PurchasePage() {
  const [searchParams] = useSearchParams();
  const { products: allProducts, categories, status, retry } = useProducts();
  const query = searchParams.get('q')?.trim() ?? '';
  // An unknown category falls back to showing every product.
  const category = categories.find((c) => c.id === searchParams.get('category'));

  let products = allProducts;
  let eyebrow = 'All products';
  if (query) {
    // Search covers every product, matching its name or category name.
    const needle = query.toLowerCase();
    products = allProducts.filter((product) =>
      `${product.name} ${product.categoryName}`.toLowerCase().includes(needle),
    );
    eyebrow = `Results for "${query}"`;
  } else if (category) {
    products = allProducts.filter((product) => product.categoryId === category.id);
    eyebrow = 'Browse by category';
  }

  return (
    <main className="purchase-page">
      {!query && !category && <StoreHero />}
      <header className="purchase-heading" id="catalog" tabIndex={-1}>
        <div>
          <p className="purchase-eyebrow">{eyebrow}</p>
          <h1>{query ? 'Search results' : category ? category.name : 'The shelf'}</h1>
        </div>
        <div className="purchase-heading-meta">
          {(query || category) && <Link to={PATHS.purchase}>Clear filters</Link>}
          {status === 'ready' && (
            <p className="purchase-product-count" role="status">
              {products.length} {products.length === 1 ? 'product' : 'products'}
            </p>
          )}
        </div>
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
