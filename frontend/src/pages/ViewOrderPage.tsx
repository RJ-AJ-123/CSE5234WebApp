import { useNavigate } from 'react-router-dom';
import OrderInformation from '../components/order/OrderInformation';
import OrderItems from '../components/order/OrderItems';
import { useCheckout } from '../context/useCheckout';
import { useProducts } from '../context/useProducts';
import { PATHS } from '../router/paths';
import { buildOrderSummary } from '../utils/orderPricing';

function ViewOrderPage() {
  const navigate = useNavigate();
  const { cart, payment, shipping, confirmOrder } = useCheckout();
  const { products } = useProducts();
  const order = buildOrderSummary(cart, products);

  const handleConfirmOrder = () => {
    confirmOrder();
    navigate(PATHS.viewConfirmation);
  };

  return (
    <main>
      <h1>View Order</h1>
      <h2>Order Summary</h2>
      <OrderItems order={order} />
      <OrderInformation payment={payment} shipping={shipping} />
      <div>
        <button type="button" onClick={() => navigate(PATHS.shippingEntry)}>
          Back
        </button>
        <button
          type="button"
          onClick={handleConfirmOrder}
          disabled={order.lines.length === 0}
        >
          Confirm Order
        </button>
      </div>
    </main>
  );
}

export default ViewOrderPage;
