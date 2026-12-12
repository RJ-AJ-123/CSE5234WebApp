import { describe, expect, it } from 'vitest';
import { cardNumberDigits, formatCardNumber } from './cardNumber';

describe('card number helpers', () => {
  it('strips non-digits and caps the length at 19', () => {
    expect(cardNumberDigits('4111-1111 1111x1111')).toBe('4111111111111111');
    expect(cardNumberDigits('1'.repeat(25))).toHaveLength(19);
  });

  it('groups digits in blocks of four', () => {
    expect(formatCardNumber('4111111111111111')).toBe('4111 1111 1111 1111');
    expect(formatCardNumber('41111')).toBe('4111 1');
  });
});
