import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import ShippingForm from '../components/shipping/ShippingForm';
import { useCheckout } from '../context/useCheckout';
import { PATHS } from '../router/paths';
import { isShippingValid } from '../utils/validation';

function ShippingEntryPage() {
  const navigate = useNavigate();
  const { shipping, setShipping } = useCheckout();
  const [submitted, setSubmitted] = useState(false);

  const handleNext = () => {
    setSubmitted(true);
    if (isShippingValid(shipping)) {
      navigate(PATHS.viewOrder);
    }
  };

  return (
    <main>
      <h1>Shipping Entry</h1>
      <ShippingForm value={shipping} onChange={setShipping} showErrors={submitted} />
      <div>
        <button type="button" onClick={() => navigate(PATHS.paymentEntry)}>
          Back
        </button>
        <button type="button" onClick={handleNext}>
          Next
        </button>
      </div>
    </main>
  );
}

export default ShippingEntryPage;
