import type { ReactNode } from 'react';
import paymentBunny from '../../assets/brand/pixel-bunny-payment.png';
import shippingBunny from '../../assets/brand/pixel-bunny-shipping.png';
import { useCheckout } from '../../context/useCheckout';
import { useProducts } from '../../context/useProducts';
import { buildOrderSummary } from '../../utils/orderPricing';
import WindowPanel from '../layout/WindowPanel';
import OrderSummaryPanel from '../order/OrderSummaryPanel';
import CheckoutDecorations from './CheckoutDecorations';
import CheckoutProgress from './CheckoutProgress';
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
  const { products } = useProducts();
  const order = buildOrderSummary(cart, products);
  const { title, step, mascot } = ENTRY_VARIANTS[variant];

  return (
    <main className="checkout-entry-page">
      <CheckoutProgress currentStep={step} />
      <div className="checkout-entry-panels">
        <WindowPanel title={title} headingId={`${variant}-heading`} headingLevel="h1" className="checkout-entry-window">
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
        </WindowPanel>
        <OrderSummaryPanel order={order} />
      </div>
      <CheckoutDecorations variant={variant} />
    </main>
  );
}

export default CheckoutEntryLayout;
