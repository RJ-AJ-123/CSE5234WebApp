import '../../styles/checkout-security-badge.css';

interface CheckoutSecurityBadgeProps {
  variant?: 'payment' | 'shipping';
}

function CheckoutSecurityBadge({ variant = 'payment' }: CheckoutSecurityBadgeProps) {
  return (
    <div className="checkout-security-badge">
      {variant === 'payment' ? (
        <svg viewBox="0 0 24 28" aria-hidden="true" focusable="false" shapeRendering="crispEdges">
          <path
            fill="currentColor"
            fillRule="evenodd"
            d="M8 0h8v2h3v3h2v7h3v16H0V12h3V5h2V2h3z M7 12h10V5H7z"
          />
          <path fill="var(--color-white)" d="M10 16h4v4h-1v4h-2v-4h-1z" />
        </svg>
      ) : (
        <svg viewBox="0 0 28 24" aria-hidden="true" focusable="false" shapeRendering="crispEdges">
          <path fill="currentColor" fillRule="evenodd" d="M0 2h17v5h6v3h3v3h2v7h-4v4h-6v-4H9v4H3v-4H0z M19 10v5h6v-2h-3v-3z" />
          <path fill="var(--color-white)" d="M5 19h2v3H5z M20 19h2v3h-2z" />
        </svg>
      )}
      <span>
        {variant === 'payment' ? 'SECURE CHECKOUT' : 'FAST SHIPPING'}{' '}
        <span aria-hidden="true">·</span>{' '}
        {variant === 'payment' ? 'SSL ENCRYPTED' : '2-3 BUSINESS DAYS'}
      </span>
    </div>
  );
}

export default CheckoutSecurityBadge;
