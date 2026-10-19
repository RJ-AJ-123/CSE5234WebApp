import { Link, useSearchParams } from 'react-router-dom';
import ProductList from '../components/purchase/ProductList';
import ProductPagination from '../components/purchase/ProductPagination';
import StoreHero from '../components/purchase/StoreHero';
import { CATEGORIES } from '../data/categories';
import { PRODUCTS } from '../data/products';
import { PATHS } from '../router/paths';

function PurchasePage() {
  const [searchParams] = useSearchParams();
  const query = searchParams.get('q')?.trim() ?? '';
  // An unknown category falls back to showing every product.
  const category = CATEGORIES.find((c) => c.id === searchParams.get('category'));

  let products = PRODUCTS;
  let eyebrow = 'All products';
  if (query) {
    // Search covers every product, matching its name or category name.
    const needle = query.toLowerCase();
    products = PRODUCTS.filter((product) => {
      const categoryName = CATEGORIES.find((c) => c.id === product.categoryId)?.name ?? '';
      return `${product.name} ${categoryName}`.toLowerCase().includes(needle);
    });
    eyebrow = `Results for "${query}"`;
  } else if (category) {
    products = PRODUCTS.filter((product) => product.categoryId === category.id);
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
        <p className="purchase-product-count">
          {products.length} {products.length === 1 ? 'product' : 'products'}
        </p>
      </header>
      {products.length > 0 ? (
        <>
          <ProductList products={products} />
          <ProductPagination />
        </>
      ) : (
        <div className="purchase-empty">
          <p>No products match &ldquo;{query}&rdquo;.</p>
          <Link to={PATHS.purchase}>Show all products</Link>
        </div>
      )}
    </main>
  );
}

export default PurchasePage;
