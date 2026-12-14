export const PATHS = {
  home: '/',
  purchase: '/purchase',
  product: '/purchase/product/:productId',
  seller: '/sellers/:sellerId',
  aboutUs: '/about',
  contactUs: '/contact',
  paymentEntry: '/purchase/paymentEntry',
  shippingEntry: '/purchase/shippingEntry',
  viewOrder: '/purchase/viewOrder',
  viewConfirmation: '/purchase/viewConfirmation',
} as const;

export function productPath(productId: string): string {
  return PATHS.product.replace(':productId', encodeURIComponent(productId));
}

export function categoryPath(categoryId: string): string {
  return `${PATHS.purchase}?category=${encodeURIComponent(categoryId)}`;
}

export function sellerPath(sellerId: string): string {
  return PATHS.seller.replace(':sellerId', encodeURIComponent(sellerId));
}

export function searchPath(query: string): string {
  return `${PATHS.purchase}?q=${encodeURIComponent(query)}`;
}
