import type { ReactNode } from 'react';
import '../../styles/checkout-window.css';

interface CheckoutWindowProps {
  title: string;
  headingId: string;
  headingLevel?: 'h1' | 'h2';
  className?: string;
  children: ReactNode;
}

function CheckoutWindow({
  title,
  headingId,
  headingLevel: Heading = 'h2',
  className = '',
  children,
}: CheckoutWindowProps) {
  return (
    <section className={`checkout-window ${className}`} aria-labelledby={headingId}>
      <header className="checkout-window-titlebar">
        <Heading id={headingId}>{title}</Heading>
        <span className="checkout-window-close" aria-hidden="true">[ × ]</span>
      </header>
      <div className="checkout-window-body">{children}</div>
    </section>
  );
}

export default CheckoutWindow;
