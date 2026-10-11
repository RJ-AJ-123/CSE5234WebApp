import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import PaymentForm from '../components/payment/PaymentForm';
import { useCheckout } from '../context/useCheckout';
import { PATHS } from '../router/paths';
import { isPaymentValid } from '../utils/validation';

function PaymentEntryPage() {
  const navigate = useNavigate();
  const { payment, setPayment } = useCheckout();
  const [submitted, setSubmitted] = useState(false);

  const handleNext = () => {
    setSubmitted(true);
    if (isPaymentValid(payment)) {
      navigate(PATHS.shippingEntry);
    }
  };

  return (
    <main>
      <h1>Payment Entry</h1>
      <PaymentForm value={payment} onChange={setPayment} showErrors={submitted} />
      <div>
        <button type="button" onClick={() => navigate(PATHS.purchase)}>
          Back
        </button>
        <button type="button" onClick={handleNext}>
          Next
        </button>
      </div>
    </main>
  );
}

export default PaymentEntryPage;
