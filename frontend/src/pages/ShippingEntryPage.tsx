import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import CheckoutProgress from '../components/checkout/CheckoutProgress';
import CheckoutSecurityBadge from '../components/checkout/CheckoutSecurityBadge';
import ShippingForm from '../components/shipping/ShippingForm';
import { useCheckout } from '../context/useCheckout';
import { PATHS } from '../router/paths';
import { isShippingValid } from '../utils/validation';
import '../styles/shipping-page.css';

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
    <main className="shipping-page">
      <CheckoutProgress currentStep="ship" />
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
      <div className="shipping-page-badge">
        <CheckoutSecurityBadge variant="shipping" />
      </div>
    </main>
  );
}

export default ShippingEntryPage;
