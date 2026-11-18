import type { OrderItemsProps } from '../../models/componentProps';
import '../../styles/order-items.css';

function OrderItems({ order, showTotal = true }: OrderItemsProps) {
  if (order.lines.length === 0) {
    return <p className="order-items-empty">Your cart is empty.</p>;
  }

  return (
    <>
      <ul className="order-items" aria-label="Order items">
        {order.lines.map((line) => (
          <li className="order-item" key={line.productId}>
            {line.imageUrl ? (
              <img
                className="order-item-image"
                src={line.imageUrl}
                alt=""
                width={80}
                height={80}
              />
            ) : (
              <span className="order-item-image order-item-image--empty" aria-hidden="true" />
            )}
            <div className="order-item-details">
              <h3 className="order-item-name">{line.name}</h3>
              <p className="order-item-meta">
                ${line.unitPrice.toFixed(2)} × {line.quantity}
              </p>
            </div>
            <p className="order-item-total">
              <span className="visually-hidden">Subtotal: </span>${line.lineTotal.toFixed(2)}
            </p>
          </li>
        ))}
      </ul>
      {showTotal && (
        <p className="order-items-total">
          <span>Total</span>
          <strong>${order.totalCost.toFixed(2)}</strong>
        </p>
      )}
    </>
  );
}

export default OrderItems;
