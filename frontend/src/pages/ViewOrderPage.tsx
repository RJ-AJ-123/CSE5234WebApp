import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import OrderInformation from '../components/order/OrderInformation';
import OrderItems from '../components/order/OrderItems';
import { useCheckout } from '../context/useCheckout';
import { useProducts } from '../context/useProducts';
import { PATHS } from '../router/paths';
import { buildOrderSummary } from '../utils/orderPricing';

function ViewOrderPage() {
  const navigate = useNavigate();
  const { cart, payment, shipping, confirmOrder, isPlacingOrder } = useCheckout();
  const { products } = useProducts();
  const order = buildOrderSummary(cart, products);
  const [error, setError] = useState<string | null>(null);

  const [paymentDeclined, setPaymentDeclined] = useState(false);

  const handleConfirmOrder = async () => {
    setError(null);
    setPaymentDeclined(false);
    let result;
    try {
      result = await confirmOrder();
    } catch (caught) {
      console.error('Failed to place order', caught);
      setError('We could not place your order. Please try again.');
      return;
    }

    if (result.kind === 'confirmed') {
      navigate(PATHS.viewConfirmation);
    } else if (result.kind === 'insufficientStock') {
      const name = products.find((p) => p.id === result.productId)?.name ?? result.productId;
      setError(`Only ${result.availableQuantity} left of ${name}. Please lower the quantity and try again.`);
    } else if (result.kind === 'paymentDeclined') {
      setPaymentDeclined(true);
      setError('Your payment was declined. Please check your card details and try again.');
    } else {
      setError(result.message);
    }
  };

  return (
    <main>
      <h1>View Order</h1>
      <h2>Order Summary</h2>
      <OrderItems order={order} />
      <OrderInformation payment={payment} shipping={shipping} />
      {error && <p role="alert">{error}</p>}
      {paymentDeclined && (
        <button type="button" onClick={() => navigate(PATHS.paymentEntry)} disabled={isPlacingOrder}>
          Edit Payment
        </button>
      )}
      <div>
        <button type="button" onClick={() => navigate(PATHS.shippingEntry)} disabled={isPlacingOrder}>
          Back
        </button>
        <button
          type="button"
          onClick={handleConfirmOrder}
          disabled={order.lines.length === 0 || isPlacingOrder}
        >
          {isPlacingOrder ? 'Placing order…' : 'Confirm Order'}
        </button>
      </div>
    </main>
  );
}

export default ViewOrderPage;
