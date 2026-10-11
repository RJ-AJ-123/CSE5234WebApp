import { useNavigate } from 'react-router-dom';
import OrderItems from '../components/order/OrderItems';
import { useCheckout } from '../context/useCheckout';
import { PRODUCTS } from '../data/products';
import { PATHS } from '../router/paths';
import { buildOrderSummary } from '../utils/orderPricing';

function ViewOrderPage() {
  const navigate = useNavigate();
  const { cart } = useCheckout();
  const order = buildOrderSummary(cart, PRODUCTS);

  return (
    <main>
      <h1>View Order</h1>
      <OrderItems order={order} />
      <div>
        <button type="button" onClick={() => navigate(PATHS.shippingEntry)}>
          Back
        </button>
        <button type="button" onClick={() => navigate(PATHS.viewConfirmation)}>
          Confirm Order
        </button>
      </div>
    </main>
  );
}

export default ViewOrderPage;
