import '../../styles/checkout-progress.css';

const STEPS = [
  { id: 'pay', label: 'PAY' },
  { id: 'ship', label: 'SHIP' },
  { id: 'confirm', label: 'CONFIRM' },
  { id: 'done', label: 'DONE' },
] as const;

interface CheckoutProgressProps {
  currentStep: (typeof STEPS)[number]['id'];
}

function CheckoutProgress({ currentStep }: CheckoutProgressProps) {
  return (
    <nav className="checkout-progress" aria-label="Checkout progress">
      <ol>
        {STEPS.map((step, index) => (
          <li key={step.id} aria-current={step.id === currentStep ? 'step' : undefined}>
            {index > 0 && <span className="checkout-step-arrow" aria-hidden="true">→</span>}
            <span className="checkout-step-label">{index + 1} {step.label}</span>
          </li>
        ))}
      </ol>
    </nav>
  );
}

export default CheckoutProgress;
