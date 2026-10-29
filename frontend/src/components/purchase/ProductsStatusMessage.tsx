import type { ProductsStatusProps } from '../../models/componentProps';

/** Shown in place of products while the catalog loads or after it fails to load. */
function ProductsStatusMessage({ status, onRetry }: ProductsStatusProps) {
  if (status === 'loading') {
    return (
      <div className="purchase-empty" role="status">
        <p>Loading products…</p>
      </div>
    );
  }

  return (
    <div className="purchase-empty" role="alert">
      <p>Couldn&apos;t load products.</p>
      <button type="button" onClick={onRetry}>
        Retry
      </button>
    </div>
  );
}

export default ProductsStatusMessage;
