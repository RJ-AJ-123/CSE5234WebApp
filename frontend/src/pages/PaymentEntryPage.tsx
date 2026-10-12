import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import CheckoutEntryLayout from '../components/checkout/CheckoutEntryLayout';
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
    <CheckoutEntryLayout variant="payment" onBack={() => navigate(PATHS.purchase)} onNext={handleNext}>
      <PaymentForm value={payment} onChange={setPayment} showErrors={submitted} />
    </CheckoutEntryLayout>
  );
}

export default PaymentEntryPage;
