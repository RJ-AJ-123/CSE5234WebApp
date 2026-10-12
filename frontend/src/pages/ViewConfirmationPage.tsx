import { useNavigate } from 'react-router-dom';
import ConfirmationSummary from '../components/confirmation/ConfirmationSummary';
import { useCheckout } from '../context/useCheckout';
import { PATHS } from '../router/paths';

function ViewConfirmationPage() {
  const navigate = useNavigate();
  const { confirmation } = useCheckout();

  return (
    <main>
      <h1>View Confirmation</h1>
      {confirmation ? (
        <ConfirmationSummary confirmation={confirmation} />
      ) : (
        <p>No order has been confirmed yet. Please complete your order first.</p>
      )}
      <div>
        <button type="button" onClick={() => navigate(PATHS.purchase)}>
          Continue Shopping
        </button>
      </div>
    </main>
  );
}

export default ViewConfirmationPage;
