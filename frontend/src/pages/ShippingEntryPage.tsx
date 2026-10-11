import { useNavigate } from 'react-router-dom';
import { PATHS } from '../router/paths';

function ShippingEntryPage() {
  const navigate = useNavigate();

  return (
    <main>
      <h1>Shipping Entry</h1>
      <div>
        <button type="button" onClick={() => navigate(PATHS.paymentEntry)}>
          Back
        </button>
        <button type="button" onClick={() => navigate(PATHS.viewOrder)}>
          Next
        </button>
      </div>
    </main>
  );
}

export default ShippingEntryPage;
