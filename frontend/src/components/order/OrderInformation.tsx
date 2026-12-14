import { Link } from 'react-router-dom';
import type { PaymentInfo, ShippingInfo } from '../../models/types';
import { PATHS } from '../../router/paths';

interface OrderInformationProps {
  payment: PaymentInfo;
  shipping: ShippingInfo;
}

const NOT_PROVIDED = 'Not provided';

function OrderInformation({ payment, shipping }: OrderInformationProps) {
  const cardDigits = payment.cardNumber.replace(/\D/g, '');
  const cardLast4 = cardDigits.length >= 4 ? cardDigits.slice(-4) : null;
  const cityLine = [shipping.city.trim(), [shipping.state.trim(), shipping.zip.trim()].filter(Boolean).join(' ')]
    .filter(Boolean)
    .join(', ');

  return (
    <div className="order-info">
      <section className="order-info-card" aria-labelledby="shipping-information-heading">
        <header className="order-info-header">
          <h2 id="shipping-information-heading"><span>Confirm your</span> shipping information</h2>
          <Link className="order-info-edit" to={PATHS.shippingEntry}>
            Edit<span className="visually-hidden"> shipping information</span>
          </Link>
        </header>
        <address className="order-info-body">
          <strong>{shipping.name.trim() || NOT_PROVIDED}</strong>
          <span>{shipping.email.trim() || NOT_PROVIDED}</span>
          <span>{shipping.addressLine1.trim() || NOT_PROVIDED}</span>
          {shipping.addressLine2.trim() && <span>{shipping.addressLine2.trim()}</span>}
          <span>{cityLine || NOT_PROVIDED}</span>
        </address>
      </section>
      <section className="order-info-card" aria-labelledby="payment-information-heading">
        <header className="order-info-header">
          <h2 id="payment-information-heading"><span>Confirm your</span> payment information</h2>
          <Link className="order-info-edit" to={PATHS.paymentEntry}>
            Edit<span className="visually-hidden"> payment information</span>
          </Link>
        </header>
        <div className="order-info-body">
          <strong>{cardLast4 ? `Card ending in ${cardLast4}` : NOT_PROVIDED}</strong>
          <span>{payment.cardHolderName.trim() || NOT_PROVIDED}</span>
          <span>Expires {payment.expirationDate.trim() || NOT_PROVIDED}</span>
        </div>
      </section>
    </div>
  );
}

export default OrderInformation;
