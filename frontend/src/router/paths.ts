export const PATHS = {
  purchase: '/purchase',
  product: '/purchase/product/:productId',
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
