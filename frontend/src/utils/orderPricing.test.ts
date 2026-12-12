import { describe, expect, it } from 'vitest';
import type { Product } from '../models/types';
import { buildOrderSummary } from './orderPricing';

const products: Product[] = [
  { id: 'tessera-01', name: 'Jacket', price: 68, categoryId: 'c', categoryName: 'C', description: '' },
  { id: 'tessera-07', name: 'Locket', price: 24.5, categoryId: 'c', categoryName: 'C', description: '' },
];

describe('buildOrderSummary', () => {
  it('computes line totals and the order total', () => {
    const summary = buildOrderSummary(
      [
        { productId: 'tessera-01', quantity: 2 },
        { productId: 'tessera-07', quantity: 3 },
      ],
      products,
    );
    expect(summary.lines.map((l) => l.lineTotal)).toEqual([136, 73.5]);
    expect(summary.totalCost).toBe(209.5);
  });

  it('skips cart items whose product is no longer in the catalog', () => {
    const summary = buildOrderSummary([{ productId: 'missing', quantity: 1 }], products);
    expect(summary.lines).toHaveLength(0);
    expect(summary.totalCost).toBe(0);
  });

  it('returns an empty summary for an empty cart', () => {
    expect(buildOrderSummary([], products)).toEqual({ lines: [], totalCost: 0 });
  });
});
