import type { CartItem, OrderLine, OrderSummary, Product } from '../models/types';

export function buildOrderSummary(
  cart: CartItem[],
  products: Product[],
): OrderSummary {
  const lines: OrderLine[] = [];
  for (const item of cart) {
    const product = products.find((p) => p.id === item.productId);
    if (!product) continue;
    lines.push({
      productId: product.id,
      name: product.name,
      imageUrl: product.imageUrl,
      unitPrice: product.price,
      quantity: item.quantity,
      lineTotal: product.price * item.quantity,
    });
  }
  const totalCost = lines.reduce((sum, line) => sum + line.lineTotal, 0);
  return { lines, totalCost };
}
