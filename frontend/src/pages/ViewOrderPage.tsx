import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import CheckoutDecorations from '../components/checkout/CheckoutDecorations';
import CheckoutProgress from '../components/checkout/CheckoutProgress';
import WindowPanel from '../components/layout/WindowPanel';
import OrderInformation from '../components/order/OrderInformation';
import OrderItems from '../components/order/OrderItems';
import OrderSummaryPanel from '../components/order/OrderSummaryPanel';
import { useCheckout } from '../context/useCheckout';
import { useProducts } from '../context/useProducts';
import { PATHS } from '../router/paths';
import { buildOrderSummary } from '../utils/orderPricing';
import '../styles/checkout-entry.css';
import '../styles/view-order.css';

function ViewOrderPage() {
  const navigate = useNavigate();
  const { cart, payment, shipping, confirmOrder, isPlacingOrder } = useCheckout();
  const { products } = useProducts();
  const order = buildOrderSummary(cart, products);
  const [error, setError] = useState<string | null>(null);

  const [paymentDeclined, setPaymentDeclined] = useState(false);
  const itemCount = order.lines.reduce((sum, line) => sum + line.quantity, 0);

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

  const actions = (
    <>
      {error && (
        <div className="view-order-alert" role="alert">
          <p>{error}</p>
          {paymentDeclined && (
            <button
              className="view-order-alert-action"
              type="button"
              onClick={() => navigate(PATHS.paymentEntry)}
              disabled={isPlacingOrder}
            >
              Edit Payment
            </button>
          )}
        </div>
      )}
      <button
        className="checkout-action checkout-action-primary view-order-place"
        type="button"
        onClick={handleConfirmOrder}
        disabled={order.lines.length === 0 || isPlacingOrder}
      >
        {isPlacingOrder ? 'Placing order…' : 'Place Order'}
      </button>
      <button
        className="view-order-back"
        type="button"
        onClick={() => navigate(PATHS.shippingEntry)}
        disabled={isPlacingOrder}
      >
        ← Back to shipping
      </button>
    </>
  );

  return (
    <main className="checkout-entry-page view-order-page">
      <CheckoutProgress currentStep="confirm" />
      <div className="checkout-entry-panels">
        <WindowPanel
          title="REVIEW YOUR ORDER"
          headingId="view-order-heading"
          headingLevel="h1"
          className="view-order-window"
        >
          <p className="view-order-intro">
            Please double-check your order before placing it.
          </p>
          <section className="view-order-section" aria-labelledby="view-order-items-heading">
            <h2 id="view-order-items-heading" className="view-order-section-title">
              Items ({itemCount})
            </h2>
            <OrderItems order={order} showTotal={false} />
          </section>
          <OrderInformation payment={payment} shipping={shipping} />
        </WindowPanel>
        <OrderSummaryPanel order={order} showLines={false} actions={actions} />
      </div>
      <CheckoutDecorations />
    </main>
  );
}

export default ViewOrderPage;
