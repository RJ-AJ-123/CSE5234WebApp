import { useEffect, useRef } from 'react';
import type { CartPanelProps } from '../../models/componentProps';

function CartPanel({
  order,
  isOpen,
  onSetQuantity,
  onRemove,
  onClose,
  onCheckout,
}: CartPanelProps) {
  const dialogRef = useRef<HTMLDialogElement>(null);

  useEffect(() => {
    const dialog = dialogRef.current;
    if (!dialog || !isOpen) return;

    if (!dialog.open) dialog.showModal();
    const previousOverflow = document.body.style.overflow;
    document.body.style.overflow = 'hidden';

    return () => {
      document.body.style.overflow = previousOverflow;
      if (dialog.open) dialog.close();
    };
  }, [isOpen]);

  return (
    <dialog
      ref={dialogRef}
      id="shopping-cart"
      className="cart-panel"
      aria-labelledby="shopping-cart-heading"
      onCancel={(event) => {
        event.preventDefault();
        onClose();
      }}
      onClose={onClose}
      onClick={(event) => {
        if (event.target === event.currentTarget) onClose();
      }}
    >
      <div className="cart-panel-content">
        <div className="cart-panel-header">
          <h2 id="shopping-cart-heading">Shopping Cart</h2>
          <button type="button" onClick={onClose}>Close</button>
        </div>

        {order.lines.length === 0 ? (
          <p>Your cart is empty. Add products from the store to get started.</p>
        ) : (
          <ul className="cart-items">
            {order.lines.map((line) => (
              <li key={line.productId} className="cart-item">
                <div className="cart-item-heading">
                  <h3>{line.name}</h3>
                  <button
                    type="button"
                    aria-label={`Remove ${line.name}`}
                    onClick={() => onRemove(line.productId)}
                  >
                    Remove
                  </button>
                </div>
                <p>Price: ${line.unitPrice.toFixed(2)}</p>
                <div className="cart-item-controls">
                  <label htmlFor={`cart-qty-${line.productId}`}>Quantity</label>
                  <input
                    id={`cart-qty-${line.productId}`}
                    aria-label={`Quantity for ${line.name}`}
                    type="number"
                    min={1}
                    step={1}
                    value={line.quantity}
                    onChange={(event) => {
                      const quantity = event.target.valueAsNumber;
                      if (Number.isSafeInteger(quantity) && quantity > 0) {
                        onSetQuantity(line.productId, quantity);
                      }
                    }}
                  />
                  <span>Subtotal: ${line.lineTotal.toFixed(2)}</span>
                </div>
              </li>
            ))}
          </ul>
        )}

        <p className="cart-total">
          <span>Total</span>
          <strong>${order.totalCost.toFixed(2)}</strong>
        </p>
        <button
          type="button"
          className="cart-checkout"
          disabled={order.lines.length === 0}
          onClick={onCheckout}
        >
          Go to Checkout
        </button>
      </div>
    </dialog>
  );
}

export default CartPanel;
