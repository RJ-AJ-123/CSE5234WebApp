import type { OrderConfirmation } from '../../models/types';
import OrderItems from '../order/OrderItems';

interface ConfirmationSummaryProps {
  confirmation: OrderConfirmation;
}

function ConfirmationSummary({ confirmation }: ConfirmationSummaryProps) {
  return (
    <section aria-labelledby="confirmation-summary-heading">
      <p>Thank you for your order!</p>
      <p>Confirmation Number: {confirmation.confirmationNumber}</p>
      <h2 id="confirmation-summary-heading">Order Summary</h2>
      <OrderItems order={confirmation.order} />
    </section>
  );
}

export default ConfirmationSummary;
