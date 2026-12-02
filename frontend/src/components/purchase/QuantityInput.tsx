import type { QuantityInputProps } from '../../models/componentProps';

function QuantityInput({ id, value, onChange }: QuantityInputProps) {
  return (
    <div className="quantity-control">
      <input
        id={id}
        type="number"
        min={1}
        step={1}
        value={value}
        onChange={(e) => {
          const next = Number.parseInt(e.target.value, 10);
          onChange(Number.isNaN(next) || next < 1 ? 1 : next);
        }}
      />
      <div className="quantity-control-actions">
        <button type="button" className="quantity-control-step" aria-label="Increase quantity" aria-controls={id} onClick={() => onChange(value + 1)}>
          <svg viewBox="0 0 20 14" aria-hidden="true">
            <path className="quantity-arrow-shadow" transform="translate(2 2)" d="M2 10V8H4V6H6V4H8V2H10V4H12V6H14V8H16V10Z" />
            <path className="quantity-arrow-face" d="M2 10V8H4V6H6V4H8V2H10V4H12V6H14V8H16V10Z" />
          </svg>
        </button>
        <button type="button" className="quantity-control-step" aria-label="Decrease quantity" aria-controls={id} disabled={value <= 1} onClick={() => onChange(Math.max(1, value - 1))}>
          <svg viewBox="0 0 20 14" aria-hidden="true">
            <path className="quantity-arrow-shadow" transform="translate(2 2)" d="M2 2H16V4H14V6H12V8H10V10H8V8H6V6H4V4H2Z" />
            <path className="quantity-arrow-face" d="M2 2H16V4H14V6H12V8H10V10H8V8H6V6H4V4H2Z" />
          </svg>
        </button>
      </div>
    </div>
  );
}

export default QuantityInput;
