import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import type { PaymentInfo, ShippingInfo } from '../models/types';
import { getEmailError, getPaymentErrors, getShippingErrors, isPaymentValid, isShippingValid } from './validation';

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

describe('customer email validation (AC-UI-9, AC-UI-10)', () => {
  const REQUIRED = 'Email is required.';
  const INVALID = 'Enter a valid email address (e.g. name@example.com).';

  it('requires an email: empty or blank is a "required" error', () => {
    expect(getEmailError('')).toBe(REQUIRED);
    expect(getEmailError('   ')).toBe(REQUIRED);
    expect(getShippingErrors({ ...validShipping, email: '' }).email).toBe(REQUIRED);
    expect(isShippingValid({ ...validShipping, email: '' })).toBe(false);
  });

  it.each([
    'ada',
    'ada@',
    '@example.com',
    'ada@example',
    'ada@example.c',
    'ada@ex ample.com',
    'ada lovelace@example.com',
    'a@b@c.com',
  ])('rejects malformed address %j with a field-specific message', (email) => {
    expect(getEmailError(email)).toBe(INVALID);
    expect(getShippingErrors({ ...validShipping, email }).email).toBe(INVALID);
    expect(isShippingValid({ ...validShipping, email })).toBe(false);
  });

  it.each(['ada@example.com', 'a.b+c@mail.co.uk', 'ADA@EXAMPLE.ORG'])('accepts valid address %j', (email) => {
    expect(getEmailError(email)).toBeUndefined();
    expect(getShippingErrors({ ...validShipping, email })).toEqual({});
  });

  it('ignores surrounding spaces from copy-paste', () => {
    expect(getEmailError('  ada@example.com  ')).toBeUndefined();
  });

  it('rejects addresses longer than 254 characters', () => {
    const local = 'a'.repeat(64);
    const longEmail = `${local}@${'b'.repeat(190)}.com`; // 64 + 1 + 194 = 259
    expect(longEmail.length).toBeGreaterThan(254);
    expect(getEmailError(longEmail)).toBe(INVALID);
  });

  it('only flags the email when everything else is valid', () => {
    expect(Object.keys(getShippingErrors({ ...validShipping, email: 'ada@example' }))).toEqual(['email']);
  });
});
