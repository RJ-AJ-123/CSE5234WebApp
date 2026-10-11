import type { PaymentInfo, ShippingInfo } from '../models/types';

export interface PaymentFieldErrors {
  cardHolderName?: string;
  cardNumber?: string;
  expirationDate?: string;
  cvvCode?: string;
}

export interface ShippingFieldErrors {
  name?: string;
  addressLine1?: string;
  city?: string;
  state?: string;
  zip?: string;
}

function isExpirationValid(value: string): boolean {
  const match = /^(\d{2})\/(\d{2})$/.exec(value.trim());
  if (!match) return false;

  const month = Number(match[1]);
  if (month < 1 || month > 12) return false;

  const fullYear = 2000 + Number(match[2]);
  const now = new Date();
  const currentYear = now.getFullYear();
  const currentMonth = now.getMonth() + 1;

  if (fullYear < currentYear) return false;
  if (fullYear === currentYear && month < currentMonth) return false;
  return true;
}

export function getPaymentErrors(payment: PaymentInfo): PaymentFieldErrors {
  const errors: PaymentFieldErrors = {};

  if (!payment.cardHolderName.trim()) {
    errors.cardHolderName = 'Card holder name is required.';
  }

  const digitsOnly = payment.cardNumber.replace(/\s+/g, '');
  if (!digitsOnly) {
    errors.cardNumber = 'Card number is required.';
  } else if (!/^\d{13,19}$/.test(digitsOnly)) {
    errors.cardNumber = 'Card number must be 13-19 digits.';
  }

  if (!payment.expirationDate.trim()) {
    errors.expirationDate = 'Expiration date is required.';
  } else if (!isExpirationValid(payment.expirationDate)) {
    errors.expirationDate = 'Use MM/YY with a month that has not passed.';
  }

  const cvv = payment.cvvCode.trim();
  if (!cvv) {
    errors.cvvCode = 'CVV is required.';
  } else if (!/^\d{3,4}$/.test(cvv)) {
    errors.cvvCode = 'CVV must be 3-4 digits.';
  }

  return errors;
}

export function isPaymentValid(payment: PaymentInfo): boolean {
  return Object.keys(getPaymentErrors(payment)).length === 0;
}

export function getShippingErrors(shipping: ShippingInfo): ShippingFieldErrors {
  const errors: ShippingFieldErrors = {};

  if (!shipping.name.trim()) {
    errors.name = 'Name is required.';
  }
  if (!shipping.addressLine1.trim()) {
    errors.addressLine1 = 'Address is required.';
  }
  if (!shipping.city.trim()) {
    errors.city = 'City is required.';
  }
  if (!shipping.state.trim()) {
    errors.state = 'State is required.';
  }

  const zip = shipping.zip.trim();
  if (!zip) {
    errors.zip = 'ZIP code is required.';
  } else if (!/^\d{5}(-\d{4})?$/.test(zip)) {
    errors.zip = 'Use a 5-digit ZIP or ZIP+4 (e.g. 12345 or 12345-6789).';
  }

  return errors;
}

export function isShippingValid(shipping: ShippingInfo): boolean {
  return Object.keys(getShippingErrors(shipping)).length === 0;
}
