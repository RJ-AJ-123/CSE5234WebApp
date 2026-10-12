import { LuShoppingBag } from 'react-icons/lu';
import type { CartTriggerProps } from '../../models/componentProps';

function CartTrigger({ itemCount, isOpen, onOpen }: CartTriggerProps) {
  return (
    <button
      className="cart-trigger"
      type="button"
      aria-haspopup="dialog"
      aria-controls="shopping-cart"
      aria-expanded={isOpen}
      onClick={onOpen}
    >
      <LuShoppingBag className="cart-trigger-icon" aria-hidden="true" focusable="false" />
      <span aria-live="polite" aria-atomic="true">CART ({itemCount})</span>
    </button>
  );
}

export default CartTrigger;
