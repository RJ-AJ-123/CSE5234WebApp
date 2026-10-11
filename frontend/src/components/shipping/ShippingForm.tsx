import type { ChangeEvent } from 'react';
import type { ShippingInfo } from '../../models/types';
import { getShippingErrors } from '../../utils/validation';

interface ShippingFormProps {
  value: ShippingInfo;
  onChange: (next: ShippingInfo) => void;
  showErrors?: boolean;
}

function ShippingForm({ value, onChange, showErrors = false }: ShippingFormProps) {
  const errors = showErrors ? getShippingErrors(value) : {};

  const handleChange =
    (field: keyof ShippingInfo) => (event: ChangeEvent<HTMLInputElement>) => {
      onChange({ ...value, [field]: event.target.value });
    };

  return (
    <div>
      <div>
        <label htmlFor="name">Name</label>
        <input
          id="name"
          type="text"
          autoComplete="name"
          value={value.name}
          onChange={handleChange('name')}
        />
        {errors.name && <p role="alert">{errors.name}</p>}
      </div>
      <div>
        <label htmlFor="addressLine1">Address Line 1</label>
        <input
          id="addressLine1"
          type="text"
          autoComplete="address-line1"
          value={value.addressLine1}
          onChange={handleChange('addressLine1')}
        />
        {errors.addressLine1 && <p role="alert">{errors.addressLine1}</p>}
      </div>
      <div>
        <label htmlFor="addressLine2">Address Line 2 (optional)</label>
        <input
          id="addressLine2"
          type="text"
          autoComplete="address-line2"
          value={value.addressLine2}
          onChange={handleChange('addressLine2')}
        />
      </div>
      <div>
        <label htmlFor="city">City</label>
        <input
          id="city"
          type="text"
          autoComplete="address-level2"
          value={value.city}
          onChange={handleChange('city')}
        />
        {errors.city && <p role="alert">{errors.city}</p>}
      </div>
      <div>
        <label htmlFor="state">State</label>
        <input
          id="state"
          type="text"
          autoComplete="address-level1"
          value={value.state}
          onChange={handleChange('state')}
        />
        {errors.state && <p role="alert">{errors.state}</p>}
      </div>
      <div>
        <label htmlFor="zip">ZIP</label>
        <input
          id="zip"
          type="text"
          autoComplete="postal-code"
          value={value.zip}
          onChange={handleChange('zip')}
        />
        {errors.zip && <p role="alert">{errors.zip}</p>}
      </div>
    </div>
  );
}

export default ShippingForm;
