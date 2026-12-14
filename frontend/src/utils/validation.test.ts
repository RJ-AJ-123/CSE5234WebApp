import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import type { PaymentInfo, ShippingInfo } from '../models/types';
import { getPaymentErrors, getShippingErrors, isPaymentValid, isShippingValid } from './validation';

const validPayment: PaymentInfo = {
  cardHolderName: 'Ada Lovelace',
  cardNumber: '4111 1111 1111 1111',
  expirationDate: '12/30',
  cvvCode: '123',
};

const validShipping: ShippingInfo = {
  name: 'Ada Lovelace',
  email: 'ada@example.com',
  addressLine1: '281 W Lane Ave',
  addressLine2: '',
  city: 'Columbus',
  state: 'OH',
  zip: '43210',
};

describe('payment validation', () => {
  beforeEach(() => {
    vi.useFakeTimers();
    vi.setSystemTime(new Date(2026, 11, 11)); // December 2026
  });
  afterEach(() => vi.useRealTimers());

  it('accepts a complete, valid card', () => {
    expect(getPaymentErrors(validPayment)).toEqual({});
    expect(isPaymentValid(validPayment)).toBe(true);
  });

  it('requires every field', () => {
    const errors = getPaymentErrors({ cardHolderName: ' ', cardNumber: '', expirationDate: '', cvvCode: '' });
    expect(Object.keys(errors).sort()).toEqual(['cardHolderName', 'cardNumber', 'cvvCode', 'expirationDate']);
  });

  it('rejects card numbers that are too short or contain letters', () => {
    expect(getPaymentErrors({ ...validPayment, cardNumber: '4111 1111' }).cardNumber).toBeDefined();
    expect(getPaymentErrors({ ...validPayment, cardNumber: '4111 1111 1111 111a' }).cardNumber).toBeDefined();
  });

  it('rejects malformed and expired expiration dates', () => {
    expect(getPaymentErrors({ ...validPayment, expirationDate: '13/30' }).expirationDate).toBeDefined();
    expect(getPaymentErrors({ ...validPayment, expirationDate: '1230' }).expirationDate).toBeDefined();
    expect(getPaymentErrors({ ...validPayment, expirationDate: '11/26' }).expirationDate).toBeDefined();
    expect(getPaymentErrors({ ...validPayment, expirationDate: '12/26' }).expirationDate).toBeUndefined();
  });

  it('accepts 3 or 4 digit CVVs only', () => {
    expect(getPaymentErrors({ ...validPayment, cvvCode: '1234' }).cvvCode).toBeUndefined();
    expect(getPaymentErrors({ ...validPayment, cvvCode: '12' }).cvvCode).toBeDefined();
  });
});

describe('shipping validation', () => {
  it('accepts a complete address with an optional second line', () => {
    expect(isShippingValid(validShipping)).toBe(true);
  });

  it('requires name, street, city, state and ZIP', () => {
    const errors = getShippingErrors({ ...validShipping, name: '', addressLine1: '', city: '', state: '', zip: '' });
    expect(Object.keys(errors).sort()).toEqual(['addressLine1', 'city', 'name', 'state', 'zip']);
  });

  it('accepts 5-digit and ZIP+4 codes only', () => {
    expect(getShippingErrors({ ...validShipping, zip: '43210-1234' }).zip).toBeUndefined();
    expect(getShippingErrors({ ...validShipping, zip: '4321' }).zip).toBeDefined();
  });
});
