import type { OrderSummary } from '../../models/types';
import '../../styles/order-summary.css';
import CartLineItem from '../cart/CartLineItem';
import CheckoutWindow from '../checkout/CheckoutWindow';

interface OrderSummaryPanelProps {
  order: OrderSummary;
}

function OrderSummaryPanel({ order }: OrderSummaryPanelProps) {
  return (
    <CheckoutWindow
      title="YOUR ORDER"
      headingId="order-summary-heading"
      className="order-summary-panel"
    >
      {order.lines.length === 0 ? (
        <p className="order-summary-empty">Your cart is empty. Add products from the store to get started.</p>
      ) : (
        <ul className="order-summary-lines" aria-label="Order items">
          {order.lines.map((line) => (
            <CartLineItem key={line.productId} line={line} mode="readonly" />
          ))}
        </ul>
      )}

      <dl className="order-summary-totals">
        <div>
          <dt>Subtotal</dt>
          <dd>${order.totalCost.toFixed(2)}</dd>
        </div>
        <div>
          <dt>Shipping</dt>
          <dd className="order-summary-shipping">Calculated later</dd>
        </div>
        <div className="order-summary-grand-total">
          <dt>Order total</dt>
          <dd>${order.totalCost.toFixed(2)}</dd>
        </div>
      </dl>
      <p className="order-summary-note">Shipping is not included.</p>
    </CheckoutWindow>
  );
}

export default OrderSummaryPanel;
