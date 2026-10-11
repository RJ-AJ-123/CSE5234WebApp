import { useNavigate } from 'react-router-dom';
import { PATHS } from '../router/paths';

function PaymentEntryPage() {
  const navigate = useNavigate();

  return (
    <main>
      <h1>Payment Entry</h1>
      <div>
        <button type="button" onClick={() => navigate(PATHS.purchase)}>
          Back
        </button>
        <button type="button" onClick={() => navigate(PATHS.shippingEntry)}>
          Next
        </button>
      </div>
    </main>
  );
}

export default PaymentEntryPage;
