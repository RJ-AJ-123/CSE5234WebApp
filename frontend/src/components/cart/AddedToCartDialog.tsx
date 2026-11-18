import { useEffect, useRef } from 'react';
import type { MouseEvent } from 'react';
import { LuArrowRight } from 'react-icons/lu';
import type { Product } from '../../models/types';
import '../../styles/window-panel.css';
import '../../styles/added-to-cart-dialog.css';

interface AddedToCartDialogProps {
  open: boolean;
  product: Product;
  quantity: number;
  itemCount: number;
  onClose: () => void;
  onCheckout: () => void;
}

function AddedToCartDialog({
  open,
  product,
  quantity,
  itemCount,
  onClose,
  onCheckout,
}: AddedToCartDialogProps) {
  const dialogRef = useRef<HTMLDialogElement>(null);

  // Sync the native modal state with the `open` prop.
  useEffect(() => {
    const dialog = dialogRef.current;
    if (!dialog) return;
    if (open && !dialog.open) dialog.showModal();
    if (!open && dialog.open) dialog.close();
  }, [open]);

  // The dialog element covers only its own box, so a click whose target is the
  // dialog itself (not its content wrapper) landed on the backdrop.
  const handleBackdropClick = (event: MouseEvent<HTMLDialogElement>) => {
    if (event.target === dialogRef.current) onClose();
  };

  return (
    <dialog
      ref={dialogRef}
      className="added-dialog window-panel"
      aria-labelledby="added-dialog-title"
      onClose={onClose}
      onClick={handleBackdropClick}
    >
      <div className="added-dialog-content">
        <header className="window-panel-titlebar">
          <h2 id="added-dialog-title">Added to Cart</h2>
          <button
            className="added-dialog-close window-panel-close"
            type="button"
            onClick={onClose}
            aria-label="Close"
          >
            [ × ]
          </button>
        </header>
        <div className="window-panel-body added-dialog-body">
          <div className="added-dialog-item">
            {product.imageUrl && (
              <img
                className="added-dialog-image"
                src={product.imageUrl}
                alt=""
                width={96}
                height={96}
              />
            )}
            <p className="added-dialog-name">
              <strong>{quantity} ×</strong> {product.name}
            </p>
          </div>
          <p className="added-dialog-count">
            Items in cart: <strong>{itemCount}</strong>
          </p>
          <div className="added-dialog-actions">
            <button className="added-dialog-secondary" type="button" onClick={onClose}>
              Continue Shopping
            </button>
            <button className="purchase-next added-dialog-checkout" type="button" onClick={onCheckout}>
              Checkout
              <LuArrowRight aria-hidden="true" focusable="false" />
            </button>
          </div>
        </div>
      </div>
    </dialog>
  );
}

export default AddedToCartDialog;
