import { useNavigate } from 'react-router-dom';
import CheckoutProgress from '../components/checkout/CheckoutProgress';
import ConfirmationSummary from '../components/confirmation/ConfirmationSummary';
import WindowPanel from '../components/layout/WindowPanel';
import { useCheckout } from '../context/useCheckout';
import { PATHS } from '../router/paths';
import '../styles/checkout-entry.css';
import '../styles/view-order.css';
import '../styles/view-confirmation.css';

function ViewConfirmationPage() {
  const navigate = useNavigate();
  const { confirmation } = useCheckout();

  return (
    <main className="checkout-entry-page view-confirmation-page">
      <CheckoutProgress currentStep="done" />
      <WindowPanel
        title={confirmation ? 'ORDER PLACED' : 'NO ORDER YET'}
        headingId="view-confirmation-heading"
        className="view-confirmation-window"
      >
        {confirmation ? (
          <ConfirmationSummary confirmation={confirmation} />
        ) : (
          <p className="view-confirmation-empty">
            No order has been confirmed yet. Please complete your order first.
          </p>
        )}
        <div className="view-confirmation-actions">
          <button
            className="checkout-action checkout-action-primary view-confirmation-continue"
            type="button"
            onClick={() => navigate(PATHS.purchase)}
          >
            Continue Shopping
          </button>
        </div>
      </WindowPanel>
    </main>
  );
}

export default ViewConfirmationPage;
