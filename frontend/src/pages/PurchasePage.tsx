import ProductList from '../components/purchase/ProductList';
import ProductPagination from '../components/purchase/ProductPagination';
import StoreHero from '../components/purchase/StoreHero';
import { PRODUCTS } from '../data/products';

function PurchasePage() {
  return (
    <main className="purchase-page">
      <StoreHero />
      <header className="purchase-heading">
        <div>
          <p className="purchase-eyebrow">All products</p>
          <h1>THE SHELF</h1>
        </div>
        <p className="purchase-product-count">{PRODUCTS.length} products</p>
      </header>
      <ProductList products={PRODUCTS} />
      <ProductPagination />
    </main>
  );
}

export default PurchasePage;
