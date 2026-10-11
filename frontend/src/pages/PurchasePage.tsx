import { useNavigate } from 'react-router-dom';
import ProductList from '../components/purchase/ProductList';
import { PRODUCTS } from '../data/products';
import { PATHS } from '../router/paths';

function PurchasePage() {
  const navigate = useNavigate();

  return (
    <main>
      <h1>Purchase</h1>
      <ProductList products={PRODUCTS} />
      <div>
        <button type="button" onClick={() => navigate(PATHS.paymentEntry)}>
          Next
        </button>
      </div>
    </main>
  );
}

export default PurchasePage;
