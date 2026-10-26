import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useCheckout } from '../../context/useCheckout';
import { useProducts } from '../../context/useProducts';
import { PATHS } from '../../router/paths';
import { buildOrderSummary } from '../../utils/orderPricing';
import CartPanel from './CartPanel';
import CartTrigger from './CartTrigger';

function CartWidget() {
  const [isOpen, setIsOpen] = useState(false);
  const navigate = useNavigate();
  const { cart, setCartQuantity, removeCartItem, isPlacingOrder } = useCheckout();
  const itemCount = cart.reduce((sum, item) => sum + item.quantity, 0);
  const { products } = useProducts();
  const order = buildOrderSummary(cart, products);

  const handleCheckout = () => {
    setIsOpen(false);
    navigate(PATHS.paymentEntry);
  };

  return (
    <>
      <CartTrigger
        itemCount={itemCount}
        isOpen={isOpen}
        onOpen={() => setIsOpen(true)}
      />
      <CartPanel
        order={order}
        isOpen={isOpen}
        onSetQuantity={setCartQuantity}
        onRemove={removeCartItem}
        isLocked={isPlacingOrder}
        onClose={() => setIsOpen(false)}
        onCheckout={handleCheckout}
      />
    </>
  );
}

export default CartWidget;
