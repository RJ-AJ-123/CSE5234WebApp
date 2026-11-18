import type { ReactNode } from 'react';
import type { OrderSummary } from '../../models/types';
import '../../styles/order-summary.css';
import CartLineItem from '../cart/CartLineItem';
import WindowPanel from '../layout/WindowPanel';

interface OrderSummaryPanelProps {
  order: OrderSummary;
  /** Hide the item list when the page already shows it (e.g. the review step). */
  showLines?: boolean;
  /** Optional actions rendered under the totals, such as a Place Order button. */
  actions?: ReactNode;
}

function OrderSummaryPanel({ order, showLines = true, actions }: OrderSummaryPanelProps) {
  return (
    <WindowPanel
      title="YOUR ORDER"
      headingId="order-summary-heading"
      className="order-summary-panel"
    >
      {!showLines ? null : order.lines.length === 0 ? (
        <p className="order-summary-empty">Your cart is empty. Add products from the store to get started.</p>
      ) : (
        <ul className="order-summary-lines" aria-label="Order items">
          {order.lines.map((line) => (
            <CartLineItem key={line.productId} line={line} mode="readonly" />
          ))}
        </ul>
      )}

      <dl className={`order-summary-totals${showLines ? '' : ' order-summary-totals--flush'}`}>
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
      {actions && <div className="order-summary-actions">{actions}</div>}
    </WindowPanel>
  );
}

export default OrderSummaryPanel;
