import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import CheckoutEntryLayout from '../components/checkout/CheckoutEntryLayout';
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
    <CheckoutEntryLayout variant="shipping" onBack={() => navigate(PATHS.paymentEntry)} onNext={handleNext}>
      <ShippingForm value={shipping} onChange={setShipping} showErrors={submitted} />
    </CheckoutEntryLayout>
  );
}

export default ShippingEntryPage;
