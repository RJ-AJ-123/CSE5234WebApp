import { useNavigate } from 'react-router-dom';
import { PATHS } from '../router/paths';

function ViewOrderPage() {
  const navigate = useNavigate();

  return (
    <main>
      <h1>View Order</h1>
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
