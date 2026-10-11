import type { OrderItemsProps } from '../../models/componentProps';

function OrderItems({ order }: OrderItemsProps) {
  if (order.lines.length === 0) {
    return <p>Your cart is empty.</p>;
  }

  return (
    <table>
      <thead>
        <tr>
          <th>Item</th>
          <th>Price</th>
          <th>Quantity</th>
          <th>Subtotal</th>
        </tr>
      </thead>
      <tbody>
        {order.lines.map((line) => (
          <tr key={line.productId}>
            <td>{line.name}</td>
            <td>${line.unitPrice.toFixed(2)}</td>
            <td>{line.quantity}</td>
            <td>${line.lineTotal.toFixed(2)}</td>
          </tr>
        ))}
      </tbody>
      <tfoot>
        <tr>
          <td colSpan={3}>Total</td>
          <td>${order.totalCost.toFixed(2)}</td>
        </tr>
      </tfoot>
    </table>
  );
}

export default OrderItems;
