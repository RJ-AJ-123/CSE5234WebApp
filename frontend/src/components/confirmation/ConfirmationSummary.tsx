import type { OrderConfirmation } from '../../models/types';
import OrderItems from '../order/OrderItems';

interface ConfirmationSummaryProps {
  confirmation: OrderConfirmation;
}

function ConfirmationSummary({ confirmation }: ConfirmationSummaryProps) {
  const itemCount = confirmation.order.lines.reduce((sum, line) => sum + line.quantity, 0);

  return (
    <>
      <div className="confirmation-hero">
        <span className="confirmation-check" aria-hidden="true">✓</span>
        <h1 className="confirmation-title">Thank you for your order!</h1>
        <p className="confirmation-number">
          <span>Order number</span>
          <strong>{confirmation.confirmationNumber}</strong>
        </p>
        <p className="confirmation-note">We&apos;ve received your order.</p>
      </div>
      <section className="confirmation-items" aria-labelledby="confirmation-summary-heading">
        <h2 id="confirmation-summary-heading" className="view-order-section-title">
          Items ({itemCount})
        </h2>
        <OrderItems order={confirmation.order} />
      </section>
    </>
  );
}

export default ConfirmationSummary;
