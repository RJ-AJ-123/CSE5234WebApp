import type { ReactNode } from 'react';
import paymentBunny from '../../assets/brand/pixel-bunny-payment.png';
import shippingBunny from '../../assets/brand/pixel-bunny-shipping.png';
import { useCheckout } from '../../context/useCheckout';
import { PRODUCTS } from '../../data/products';
import { buildOrderSummary } from '../../utils/orderPricing';
import OrderSummaryPanel from '../order/OrderSummaryPanel';
import CheckoutDecorations from './CheckoutDecorations';
import CheckoutProgress from './CheckoutProgress';
import CheckoutWindow from './CheckoutWindow';
import '../../styles/checkout-entry.css';

const ENTRY_VARIANTS = {
  payment: { title: 'PAYMENT ENTRY', step: 'pay', mascot: paymentBunny },
  shipping: { title: 'SHIPPING ENTRY', step: 'ship', mascot: shippingBunny },
} as const;

interface CheckoutEntryLayoutProps {
  variant: keyof typeof ENTRY_VARIANTS;
  onBack: () => void;
  onNext: () => void;
  children: ReactNode;
}

function CheckoutEntryLayout({ variant, onBack, onNext, children }: CheckoutEntryLayoutProps) {
  const { cart } = useCheckout();
  const order = buildOrderSummary(cart, PRODUCTS);
  const { title, step, mascot } = ENTRY_VARIANTS[variant];

  return (
    <main className="checkout-entry-page">
      <CheckoutProgress currentStep={step} />
      <div className="checkout-entry-panels">
        <CheckoutWindow title={title} headingId={`${variant}-heading`} headingLevel="h1" className="checkout-entry-window">
          <form noValidate onSubmit={(event) => { event.preventDefault(); onNext(); }}>
            {children}
            <div className="checkout-actions">
              <button className="checkout-action" type="button" onClick={onBack}>
                Back
              </button>
              <button className="checkout-action checkout-action-primary" type="submit">
                Next
              </button>
            </div>
          </form>
          <img
            className="checkout-mascot pixel-art"
            src={mascot}
            alt=""
            width="1254"
            height="1254"
          />
        </CheckoutWindow>
        <OrderSummaryPanel order={order} />
      </div>
      <CheckoutDecorations variant={variant} />
    </main>
  );
}

export default CheckoutEntryLayout;
