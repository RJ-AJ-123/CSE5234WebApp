import CheckoutSecurityBadge from './CheckoutSecurityBadge';

interface CheckoutDecorationsProps {
  variant?: 'payment' | 'shipping';
}

function CheckoutDecorations({ variant = 'payment' }: CheckoutDecorationsProps) {
  return (
    <div className="checkout-decorations">
      <CheckoutSecurityBadge variant={variant} />
    </div>
  );
}

export default CheckoutDecorations;
