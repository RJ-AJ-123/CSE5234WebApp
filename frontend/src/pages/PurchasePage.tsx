import { useNavigate } from 'react-router-dom';
import ProductList from '../components/purchase/ProductList';
import { useCheckout } from '../context/useCheckout';
import { PRODUCTS } from '../data/products';
import { PATHS } from '../router/paths';

function PurchasePage() {
  const navigate = useNavigate();
  const { cart, addToCart } = useCheckout();
  const itemCount = cart.reduce((sum, item) => sum + item.quantity, 0);

  return (
    <main>
      <h1>Purchase</h1>
      <ProductList products={PRODUCTS} onAddToCart={addToCart} />
      <p>Items in cart: {itemCount}</p>
      <div>
        <button type="button" onClick={() => navigate(PATHS.paymentEntry)}>
          Next
        </button>
      </div>
    </main>
  );
}

export default PurchasePage;
