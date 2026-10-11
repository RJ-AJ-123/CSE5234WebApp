import type { ChangeEvent } from 'react';
import type { PaymentInfo } from '../../models/types';
import { getPaymentErrors } from '../../utils/validation';

interface PaymentFormProps {
  value: PaymentInfo;
  onChange: (next: PaymentInfo) => void;
  showErrors?: boolean;
}

function PaymentForm({ value, onChange, showErrors = false }: PaymentFormProps) {
  const errors = showErrors ? getPaymentErrors(value) : {};

  const handleChange =
    (field: keyof PaymentInfo) => (event: ChangeEvent<HTMLInputElement>) => {
      onChange({ ...value, [field]: event.target.value });
    };

  return (
    <div>
      <div>
        <label htmlFor="cardHolderName">Card Holder Name</label>
        <input
          id="cardHolderName"
          type="text"
          autoComplete="cc-name"
          value={value.cardHolderName}
          onChange={handleChange('cardHolderName')}
        />
        {errors.cardHolderName && <p role="alert">{errors.cardHolderName}</p>}
      </div>
      <div>
        <label htmlFor="cardNumber">Card Number</label>
        <input
          id="cardNumber"
          type="text"
          inputMode="numeric"
          autoComplete="cc-number"
          value={value.cardNumber}
          onChange={handleChange('cardNumber')}
        />
        {errors.cardNumber && <p role="alert">{errors.cardNumber}</p>}
      </div>
      <div>
        <label htmlFor="expirationDate">Expiration Date (MM/YY)</label>
        <input
          id="expirationDate"
          type="text"
          placeholder="MM/YY"
          autoComplete="cc-exp"
          value={value.expirationDate}
          onChange={handleChange('expirationDate')}
        />
        {errors.expirationDate && <p role="alert">{errors.expirationDate}</p>}
      </div>
      <div>
        <label htmlFor="cvvCode">CVV</label>
        <input
          id="cvvCode"
          type="text"
          inputMode="numeric"
          autoComplete="cc-csc"
          value={value.cvvCode}
          onChange={handleChange('cvvCode')}
        />
        {errors.cvvCode && <p role="alert">{errors.cvvCode}</p>}
      </div>
    </div>
  );
}

export default PaymentForm;
