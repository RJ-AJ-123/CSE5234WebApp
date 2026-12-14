import { afterEach, describe, expect, it, vi } from 'vitest';
import { placeOrder, type OrderRequest } from './order';

const order: OrderRequest = {
  items: [{ productId: 'tessera-01', quantity: 1 }],
  payment: { cardHolderName: 'Ada', cardNumber: '4111111111111111', expirationDate: '12/30', cvvCode: '123' },
  shipping: { name: 'Ada', email: 'ada@example.com', addressLine1: '1 Main St', addressLine2: '', city: 'Columbus', state: 'OH', zip: '43210' },
};

function respond(status: number, body: unknown) {
  vi.stubGlobal('fetch', vi.fn(async () => new Response(JSON.stringify(body), { status })));
}

describe('placeOrder', () => {
  afterEach(() => vi.unstubAllGlobals());

  it('posts the order and returns the confirmation number', async () => {
    respond(200, { confirmationNumber: 'CONF-000042' });
    await expect(placeOrder(order)).resolves.toEqual({ kind: 'confirmed', confirmationNumber: 'CONF-000042' });
    const [url, init] = vi.mocked(fetch).mock.calls[0];
    expect(String(url)).toMatch(/\/order-processing\/order$/);
    expect(init?.method).toBe('POST');
    expect(JSON.parse(String(init?.body))).toEqual(order);
  });

  it('reports which product is short when the whole order is rejected (409)', async () => {
    respond(409, { productId: 'tessera-01', availableQuantity: 0 });
    await expect(placeOrder(order)).resolves.toEqual({
      kind: 'insufficientStock',
      productId: 'tessera-01',
      availableQuantity: 0,
    });
  });

  it('maps a 402 to a declined payment', async () => {
    respond(402, { message: 'The payment was declined.' });
    await expect(placeOrder(order)).resolves.toEqual({ kind: 'paymentDeclined' });
  });

  it('passes through the server message for a 400', async () => {
    respond(400, { message: 'All payment fields are required.' });
    await expect(placeOrder(order)).resolves.toEqual({ kind: 'invalid', message: 'All payment fields are required.' });
  });

  it('returns a generic error when the network fails', async () => {
    vi.stubGlobal('fetch', vi.fn(async () => { throw new TypeError('offline'); }));
    const result = await placeOrder(order);
    expect(result.kind).toBe('error');
  });
});
