/** At or below this many units, the UI warns that stock is running low. */
export const LOW_STOCK_THRESHOLD = 5;

export type StockStatus = 'unknown' | 'out' | 'low' | 'in';

export function stockStatus(availableQuantity: number | undefined): StockStatus {
  if (availableQuantity === undefined) return 'unknown';
  if (availableQuantity <= 0) return 'out';
  if (availableQuantity <= LOW_STOCK_THRESHOLD) return 'low';
  return 'in';
}
