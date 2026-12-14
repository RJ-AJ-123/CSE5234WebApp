import { useId, type ChangeEvent } from 'react';
import type { ShippingInfo } from '../../models/types';
import { getShippingErrors } from '../../utils/validation';
import '../../styles/checkout-form.css';

interface ShippingFormProps {
  value: ShippingInfo;
  onChange: (next: ShippingInfo) => void;
  showErrors?: boolean;
}

function ShippingForm({ value, onChange, showErrors = false }: ShippingFormProps) {
  const formId = useId();
  const errors = showErrors ? getShippingErrors(value) : {};

  const handleChange =
    (field: keyof ShippingInfo) => (event: ChangeEvent<HTMLInputElement>) => {
      onChange({ ...value, [field]: event.target.value });
    };

  return (
    <div className="checkout-form">
      <div className="checkout-field">
        <label htmlFor={`${formId}-name`}>Name</label>
        <div className="checkout-field-control">
          <input
            id={`${formId}-name`}
            type="text"
            autoComplete="name"
            value={value.name}
            onChange={handleChange('name')}
            aria-invalid={errors.name ? true : undefined}
            aria-describedby={errors.name ? `${formId}-name-error` : undefined}
          />
          {errors.name && (
            <p id={`${formId}-name-error`} className="checkout-field-error" role="alert">
              {errors.name}
            </p>
          )}
        </div>
      </div>
      <div className="checkout-field">
        <label htmlFor={`${formId}-email`}>Email</label>
        <div className="checkout-field-control">
          <input
            id={`${formId}-email`}
            type="email"
            inputMode="email"
            autoComplete="email"
            spellCheck={false}
            value={value.email}
            onChange={handleChange('email')}
            aria-invalid={errors.email ? true : undefined}
            aria-describedby={errors.email ? `${formId}-email-error` : undefined}
          />
          {errors.email && (
            <p id={`${formId}-email-error`} className="checkout-field-error" role="alert">
              {errors.email}
            </p>
          )}
        </div>
      </div>
      <div className="checkout-field">
        <label htmlFor={`${formId}-addressLine1`}>Address Line 1</label>
        <div className="checkout-field-control">
          <input
            id={`${formId}-addressLine1`}
            type="text"
            autoComplete="address-line1"
            value={value.addressLine1}
            onChange={handleChange('addressLine1')}
            aria-invalid={errors.addressLine1 ? true : undefined}
            aria-describedby={errors.addressLine1 ? `${formId}-addressLine1-error` : undefined}
          />
          {errors.addressLine1 && (
            <p id={`${formId}-addressLine1-error`} className="checkout-field-error" role="alert">
              {errors.addressLine1}
            </p>
          )}
        </div>
      </div>
      <div className="checkout-field">
        <label htmlFor={`${formId}-addressLine2`}>
          <span>
            Address Line 2 <span className="checkout-field-optional">(optional)</span>
          </span>
        </label>
        <div className="checkout-field-control">
          <input
            id={`${formId}-addressLine2`}
            type="text"
            autoComplete="address-line2"
            value={value.addressLine2}
            onChange={handleChange('addressLine2')}
          />
        </div>
      </div>
      <div className="checkout-field">
        <label htmlFor={`${formId}-city`}>City</label>
        <div className="checkout-field-control">
          <input
            id={`${formId}-city`}
            type="text"
            autoComplete="address-level2"
            value={value.city}
            onChange={handleChange('city')}
            aria-invalid={errors.city ? true : undefined}
            aria-describedby={errors.city ? `${formId}-city-error` : undefined}
          />
          {errors.city && (
            <p id={`${formId}-city-error`} className="checkout-field-error" role="alert">
              {errors.city}
            </p>
          )}
        </div>
      </div>
      <div className="checkout-field">
        <label htmlFor={`${formId}-state`}>State</label>
        <div className="checkout-field-control">
          <input
            id={`${formId}-state`}
            type="text"
            autoComplete="address-level1"
            value={value.state}
            onChange={handleChange('state')}
            aria-invalid={errors.state ? true : undefined}
            aria-describedby={errors.state ? `${formId}-state-error` : undefined}
          />
          {errors.state && (
            <p id={`${formId}-state-error`} className="checkout-field-error" role="alert">
              {errors.state}
            </p>
          )}
        </div>
      </div>
      <div className="checkout-field">
        <label htmlFor={`${formId}-zip`}>ZIP</label>
        <div className="checkout-field-control">
          <input
            id={`${formId}-zip`}
            type="text"
            autoComplete="postal-code"
            value={value.zip}
            onChange={handleChange('zip')}
            aria-invalid={errors.zip ? true : undefined}
            aria-describedby={errors.zip ? `${formId}-zip-error` : undefined}
          />
          {errors.zip && (
            <p id={`${formId}-zip-error`} className="checkout-field-error" role="alert">
              {errors.zip}
            </p>
          )}
        </div>
      </div>
    </div>
  );
}

export default ShippingForm;
