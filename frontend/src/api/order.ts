import type { CartItem, PaymentInfo, ShippingInfo } from '../models/types';
import { ApiError, apiFetch } from './client';

export interface OrderRequest {
  items: CartItem[];
  payment: PaymentInfo;
  shipping: ShippingInfo;
}

export type OrderResult =
  | { kind: 'confirmed'; confirmationNumber: string }
  | { kind: 'insufficientStock'; productId: string; availableQuantity: number }
  | { kind: 'paymentDeclined' }
  | { kind: 'invalid'; message: string }
  | { kind: 'error'; message: string };

const GENERIC_ERROR = 'We could not place your order. Please try again.';

function isShortage(body: unknown): body is { productId: string; availableQuantity: number } {
  if (typeof body !== 'object' || body === null) return false;
  const shortage = body as Record<string, unknown>;
  return typeof shortage.productId === 'string' && typeof shortage.availableQuantity === 'number';
}

function messageOf(body: unknown): string | undefined {
  if (typeof body !== 'object' || body === null) return undefined;
  const message = (body as Record<string, unknown>).message;
  return typeof message === 'string' && message ? message : undefined;
}

/** Places an order; never throws for HTTP or network failures. */
export async function placeOrder(order: OrderRequest): Promise<OrderResult> {
  try {
    const body = await apiFetch<{ confirmationNumber?: unknown }>('/order-processing/order', {
      method: 'POST',
      body: JSON.stringify(order),
    });
    if (typeof body?.confirmationNumber !== 'string') {
      return { kind: 'error', message: GENERIC_ERROR };
    }
    return { kind: 'confirmed', confirmationNumber: body.confirmationNumber };
  } catch (error) {
    if (!(error instanceof ApiError)) throw error;
    if (error.status === 409 && isShortage(error.body)) {
      return { kind: 'insufficientStock', ...error.body };
    }
    if (error.status === 402) {
      return { kind: 'paymentDeclined' };
    }
    if (error.status === 400) {
      return { kind: 'invalid', message: messageOf(error.body) ?? 'Please check your payment and shipping details.' };
    }
    return { kind: 'error', message: GENERIC_ERROR };
  }
}
