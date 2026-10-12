import { useNavigate } from 'react-router-dom';
import { LuArrowRight } from 'react-icons/lu';
import ProductList from '../components/purchase/ProductList';
import ProductPagination from '../components/purchase/ProductPagination';
import StoreHero from '../components/purchase/StoreHero';
import { useCheckout } from '../context/useCheckout';
import { PRODUCTS } from '../data/products';
import { PATHS } from '../router/paths';

function PurchasePage() {
  const navigate = useNavigate();
  const { cart, addToCart } = useCheckout();
  const itemCount = cart.reduce((sum, item) => sum + item.quantity, 0);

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
      <ProductList products={PRODUCTS} onAddToCart={addToCart} />
      <ProductPagination />
      <div className="purchase-checkout">
        <p>Items in cart: <strong>{itemCount}</strong></p>
        <button
          className="purchase-next"
          type="button"
          onClick={() => navigate(PATHS.paymentEntry)}
        >
          Checkout
          <LuArrowRight aria-hidden="true" focusable="false" />
        </button>
      </div>
    </main>
  );
}

export default PurchasePage;
