import { Link } from 'react-router-dom';
import type { PaymentInfo, ShippingInfo } from '../../models/types';
import { PATHS } from '../../router/paths';

interface OrderInformationProps {
  payment: PaymentInfo;
  shipping: ShippingInfo;
}

function OrderInformation({ payment, shipping }: OrderInformationProps) {
  const cardDigits = payment.cardNumber.replace(/\D/g, '');
  const maskedCardNumber =
    cardDigits.length >= 4
      ? `Card ending in ${cardDigits.slice(-4)}`
      : 'Not provided';

  return (
    <>
      <section aria-labelledby="payment-information-heading">
        <h2 id="payment-information-heading">Payment Information</h2>
        <dl>
          <dt>Card Holder Name</dt>
          <dd>{payment.cardHolderName.trim() || 'Not provided'}</dd>
          <dt>Card Number</dt>
          <dd>{maskedCardNumber}</dd>
          <dt>Expiration Date</dt>
          <dd>{payment.expirationDate.trim() || 'Not provided'}</dd>
        </dl>
        <Link to={PATHS.paymentEntry}>Edit Payment Information</Link>
      </section>
      <section aria-labelledby="shipping-information-heading">
        <h2 id="shipping-information-heading">Shipping Information</h2>
        <dl>
          <dt>Name</dt>
          <dd>{shipping.name.trim() || 'Not provided'}</dd>
          <dt>Address Line 1</dt>
          <dd>{shipping.addressLine1.trim() || 'Not provided'}</dd>
          {shipping.addressLine2.trim() && (
            <>
              <dt>Address Line 2</dt>
              <dd>{shipping.addressLine2.trim()}</dd>
            </>
          )}
          <dt>City</dt>
          <dd>{shipping.city.trim() || 'Not provided'}</dd>
          <dt>State</dt>
          <dd>{shipping.state.trim() || 'Not provided'}</dd>
          <dt>ZIP</dt>
          <dd>{shipping.zip.trim() || 'Not provided'}</dd>
        </dl>
        <Link to={PATHS.shippingEntry}>Edit Shipping Information</Link>
      </section>
    </>
  );
}

export default OrderInformation;
