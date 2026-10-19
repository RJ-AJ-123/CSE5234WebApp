import { useSearchParams } from 'react-router-dom';
import ProductList from '../components/purchase/ProductList';
import ProductPagination from '../components/purchase/ProductPagination';
import StoreHero from '../components/purchase/StoreHero';
import { CATEGORIES } from '../data/categories';
import { PRODUCTS } from '../data/products';

function PurchasePage() {
  const [searchParams] = useSearchParams();
  // An unknown category falls back to showing every product.
  const category = CATEGORIES.find((c) => c.id === searchParams.get('category'));
  const products = category
    ? PRODUCTS.filter((product) => product.categoryId === category.id)
    : PRODUCTS;

  return (
    <main className="purchase-page">
      <StoreHero />
      <header className="purchase-heading">
        <div>
          <p className="purchase-eyebrow">{category ? category.name : 'All products'}</p>
          <h1>THE SHELF</h1>
        </div>
        <p className="purchase-product-count">
          {products.length} {products.length === 1 ? 'product' : 'products'}
        </p>
      </header>
      <ProductList products={products} />
      <ProductPagination />
    </main>
  );
}

export default PurchasePage;
