import { useEffect, useRef } from 'react';
import type { CartPanelProps } from '../../models/componentProps';
import CartLineItem from './CartLineItem';

function CartPanel({
  order,
  isOpen,
  onSetQuantity,
  onRemove,
  isLocked,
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
              <CartLineItem
                key={line.productId}
                line={line}
                mode="editable"
                onSetQuantity={onSetQuantity}
                onRemove={onRemove}
                disabled={isLocked}
              />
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
