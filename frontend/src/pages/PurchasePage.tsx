import { useEffect, useRef } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import ProductList from '../components/purchase/ProductList';
import ProductPagination from '../components/purchase/ProductPagination';
import ProductsStatusMessage from '../components/purchase/ProductsStatusMessage';
import StoreHero from '../components/purchase/StoreHero';
import { useProducts } from '../context/useProducts';
import { PATHS } from '../router/paths';

const PRODUCTS_PER_PAGE = 15;

function PurchasePage() {
  const [searchParams] = useSearchParams();
  const catalogHeading = useRef<HTMLElement>(null);
  const previousSearch = useRef(searchParams.toString());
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

  const totalPages = Math.max(1, Math.ceil(products.length / PRODUCTS_PER_PAGE));
  const requestedPage = Number(searchParams.get('page') ?? 1);
  const currentPage = Number.isSafeInteger(requestedPage) && requestedPage > 0
    ? Math.min(requestedPage, totalPages)
    : 1;
  const start = (currentPage - 1) * PRODUCTS_PER_PAGE;
  const visibleProducts = products.slice(start, start + PRODUCTS_PER_PAGE);

  useEffect(() => {
    if (status !== 'ready') return;
    const search = searchParams.toString();
    if (searchParams.has('page') || previousSearch.current !== search) {
      catalogHeading.current?.scrollIntoView({ block: 'start' });
      catalogHeading.current?.focus({ preventScroll: true });
    }
    previousSearch.current = search;
  }, [searchParams, status]);

  return (
    <main className="purchase-page">
      {!query && !category && <StoreHero />}
      <header ref={catalogHeading} className="purchase-heading" id="catalog" tabIndex={-1}>
        <div>
          <p className="purchase-eyebrow">{eyebrow}</p>
          <h1>{query ? 'Search results' : category ? category.name : 'The shelf'}</h1>
        </div>
        <div className="purchase-heading-meta">
          {(query || category) && <Link to={PATHS.purchase}>Clear filters</Link>}
          {status === 'ready' && (
            <p className="purchase-product-count" role="status">
              {totalPages > 1
                ? `${start + 1}–${start + visibleProducts.length} of ${products.length} products`
                : `${products.length} ${products.length === 1 ? 'product' : 'products'}`}
            </p>
          )}
        </div>
      </header>
      {status !== 'ready' ? (
        <ProductsStatusMessage status={status} onRetry={retry} />
      ) : products.length > 0 ? (
        <>
          <ProductList products={visibleProducts} />
          <ProductPagination currentPage={currentPage} totalPages={totalPages} />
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
