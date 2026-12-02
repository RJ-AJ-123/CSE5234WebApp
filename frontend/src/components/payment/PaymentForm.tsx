import { useId, useLayoutEffect, useRef, type ChangeEvent } from 'react';
import type { PaymentInfo } from '../../models/types';
import { getPaymentErrors } from '../../utils/validation';
import { cardNumberDigits, formatCardNumber } from '../../utils/cardNumber';
import '../../styles/checkout-form.css';

interface PaymentFormProps {
  value: PaymentInfo;
  onChange: (next: PaymentInfo) => void;
  showErrors?: boolean;
}

function PaymentForm({ value, onChange, showErrors = false }: PaymentFormProps) {
  const formId = useId();
  const cardInput = useRef<HTMLInputElement>(null);
  const cardCaret = useRef<number | null>(null);
  const errors = showErrors ? getPaymentErrors(value) : {};

  useLayoutEffect(() => {
    if (cardCaret.current !== null && cardInput.current) {
      cardInput.current.setSelectionRange(cardCaret.current, cardCaret.current);
      cardCaret.current = null;
    }
  });

  const handleCardNumberChange = (event: ChangeEvent<HTMLInputElement>) => {
    const input = event.target;
    const digitsBeforeCaret = cardNumberDigits(input.value.slice(0, input.selectionStart ?? input.value.length)).length;
    const digits = cardNumberDigits(input.value);
    // Keep the cursor next to the digit being edited, including edits in the middle.
    cardCaret.current = Math.min(
      formatCardNumber(digits).length,
      digitsBeforeCaret + Math.floor(Math.max(0, digitsBeforeCaret - 1) / 4),
    );
    onChange({ ...value, cardNumber: digits });
  };

  const handleChange =
    (field: keyof PaymentInfo) => (event: ChangeEvent<HTMLInputElement>) => {
      onChange({ ...value, [field]: event.target.value });
    };

  return (
    <div className="checkout-form">
      <div className="checkout-field">
        <label htmlFor={`${formId}-cardHolderName`}>Card Holder Name</label>
        <div className="checkout-field-control">
          <input
            id={`${formId}-cardHolderName`}
            type="text"
            autoComplete="cc-name"
            value={value.cardHolderName}
            onChange={handleChange('cardHolderName')}
            aria-invalid={errors.cardHolderName ? true : undefined}
            aria-describedby={errors.cardHolderName ? `${formId}-cardHolderName-error` : undefined}
          />
          {errors.cardHolderName && (
            <p id={`${formId}-cardHolderName-error`} className="checkout-field-error" role="alert">
              {errors.cardHolderName}
            </p>
          )}
        </div>
      </div>
      <div className="checkout-field">
        <label htmlFor={`${formId}-cardNumber`}>Card Number</label>
        <div className="checkout-field-control">
          <input
            id={`${formId}-cardNumber`}
            ref={cardInput}
            type="text"
            inputMode="numeric"
            autoComplete="cc-number"
            placeholder="1234 5678 9012 3456"
            value={formatCardNumber(value.cardNumber)}
            onChange={handleCardNumberChange}
            onKeyDown={(event) => {
              const input = event.currentTarget;
              const start = input.selectionStart;
              if (start === null || start !== input.selectionEnd) return;
              // Delete a digit along with its adjacent formatting space.
              if (event.key === 'Backspace' && start > 1 && input.value[start - 1] === ' ') {
                input.setSelectionRange(start - 2, start);
              } else if (event.key === 'Delete' && input.value[start] === ' ') {
                input.setSelectionRange(start, start + 2);
              }
            }}
            aria-invalid={errors.cardNumber ? true : undefined}
            aria-describedby={errors.cardNumber ? `${formId}-cardNumber-error` : undefined}
          />
          {errors.cardNumber && (
            <p id={`${formId}-cardNumber-error`} className="checkout-field-error" role="alert">
              {errors.cardNumber}
            </p>
          )}
        </div>
      </div>
      <div className="checkout-field">
        <label htmlFor={`${formId}-expirationDate`}>Expiration Date (MM/YY)</label>
        <div className="checkout-field-control">
          <input
            id={`${formId}-expirationDate`}
            type="text"
            placeholder="MM/YY"
            autoComplete="cc-exp"
            value={value.expirationDate}
            onChange={handleChange('expirationDate')}
            aria-invalid={errors.expirationDate ? true : undefined}
            aria-describedby={errors.expirationDate ? `${formId}-expirationDate-error` : undefined}
          />
          {errors.expirationDate && (
            <p id={`${formId}-expirationDate-error`} className="checkout-field-error" role="alert">
              {errors.expirationDate}
            </p>
          )}
        </div>
      </div>
      <div className="checkout-field">
        <label htmlFor={`${formId}-cvvCode`}>CVV</label>
        <div className="checkout-field-control">
          <input
            id={`${formId}-cvvCode`}
            type="text"
            inputMode="numeric"
            autoComplete="cc-csc"
            value={value.cvvCode}
            onChange={handleChange('cvvCode')}
            aria-invalid={errors.cvvCode ? true : undefined}
            aria-describedby={errors.cvvCode ? `${formId}-cvvCode-error` : undefined}
          />
          {errors.cvvCode && (
            <p id={`${formId}-cvvCode-error`} className="checkout-field-error" role="alert">
              {errors.cvvCode}
            </p>
          )}
        </div>
      </div>
    </div>
  );
}

export default PaymentForm;
