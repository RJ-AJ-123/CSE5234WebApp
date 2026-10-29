import type { OrderLine } from '../../models/types';

type CartLineItemProps = {
  line: OrderLine;
} & (
  | {
      mode: 'editable';
      onSetQuantity: (productId: string, quantity: number) => void;
      onRemove: (productId: string) => void;
      disabled?: boolean;
    }
  | { mode: 'readonly' }
);

function CartLineItem(props: CartLineItemProps) {
  const { line } = props;

  if (props.mode === 'readonly') {
    return (
      <li className={`cart-line-readonly${line.imageUrl ? '' : ' cart-line-readonly--text-only'}`}>
        {line.imageUrl && (
          <img
            className="cart-line-readonly-image"
            src={line.imageUrl}
            alt=""
            width={80}
            height={80}
          />
        )}
        <div className="cart-line-readonly-details">
          <h3>{line.name}</h3>
          <p className="cart-line-readonly-meta">
            Qty {line.quantity} · ${line.unitPrice.toFixed(2)} each
          </p>
          <p className="cart-line-readonly-total">
            <span>Subtotal</span>
            <strong>${line.lineTotal.toFixed(2)}</strong>
          </p>
        </div>
      </li>
    );
  }

  return (
    <li className="cart-item">
      <div className="cart-item-heading">
        <h3>{line.name}</h3>
        <button
          type="button"
          aria-label={`Remove ${line.name}`}
          disabled={props.disabled}
          onClick={() => props.onRemove(line.productId)}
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
          disabled={props.disabled}
          onChange={(event) => {
            const quantity = event.target.valueAsNumber;
            if (Number.isSafeInteger(quantity) && quantity > 0) {
              props.onSetQuantity(line.productId, quantity);
            }
          }}
        />
        <span>Subtotal: ${line.lineTotal.toFixed(2)}</span>
      </div>
    </li>
  );
}

export default CartLineItem;
