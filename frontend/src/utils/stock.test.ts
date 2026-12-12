import { describe, expect, it } from 'vitest';
import { LOW_STOCK_THRESHOLD, stockStatus } from './stock';

describe('stockStatus', () => {
  it('is unknown when the inventory service gave no quantity', () => {
    expect(stockStatus(undefined)).toBe('unknown');
  });

  it('is out of stock at zero or below', () => {
    expect(stockStatus(0)).toBe('out');
    expect(stockStatus(-1)).toBe('out');
  });

  it('is low at or below the threshold and in stock above it', () => {
    expect(stockStatus(1)).toBe('low');
    expect(stockStatus(LOW_STOCK_THRESHOLD)).toBe('low');
    expect(stockStatus(LOW_STOCK_THRESHOLD + 1)).toBe('in');
  });
});
