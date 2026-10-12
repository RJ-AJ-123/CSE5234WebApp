import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import paymentBunny from '../assets/brand/pixel-bunny-payment.png';
import CheckoutDecorations from '../components/checkout/CheckoutDecorations';
import CheckoutProgress from '../components/checkout/CheckoutProgress';
import CheckoutWindow from '../components/checkout/CheckoutWindow';
import OrderSummaryPanel from '../components/order/OrderSummaryPanel';
import PaymentForm from '../components/payment/PaymentForm';
import { useCheckout } from '../context/useCheckout';
import { PRODUCTS } from '../data/products';
import { PATHS } from '../router/paths';
import { buildOrderSummary } from '../utils/orderPricing';
import { isPaymentValid } from '../utils/validation';
import '../styles/payment-page.css';

function PaymentEntryPage() {
  const navigate = useNavigate();
  const { cart, payment, setPayment } = useCheckout();
  const [submitted, setSubmitted] = useState(false);
  const order = buildOrderSummary(cart, PRODUCTS);

  const handleNext = () => {
    setSubmitted(true);
    if (isPaymentValid(payment)) {
      navigate(PATHS.shippingEntry);
    }
  };

  return (
    <main className="payment-page">
      <CheckoutProgress currentStep="pay" />
      <div className="payment-panels">
        <CheckoutWindow title="PAYMENT ENTRY" headingId="payment-heading" headingLevel="h1" className="payment-window">
          <form noValidate onSubmit={(event) => { event.preventDefault(); handleNext(); }}>
            <PaymentForm value={payment} onChange={setPayment} showErrors={submitted} />
            <div className="payment-actions">
              <button className="payment-action" type="button" onClick={() => navigate(PATHS.purchase)}>
                Back
              </button>
              <button className="payment-action payment-action-primary" type="submit">
                Next
              </button>
            </div>
          </form>
          <img
            className="checkout-payment-bunny pixel-art"
            src={paymentBunny}
            alt=""
            width="1254"
            height="1254"
          />
        </CheckoutWindow>
        <OrderSummaryPanel order={order} />
      </div>
      <CheckoutDecorations />
    </main>
  );
}

export default PaymentEntryPage;
