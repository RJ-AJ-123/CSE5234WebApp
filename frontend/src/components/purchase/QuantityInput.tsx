import type { QuantityInputProps } from '../../models/componentProps';

function QuantityInput({ id, value, onChange }: QuantityInputProps) {
  return (
    <input
      id={id}
      type="number"
      min={1}
      value={value}
      onChange={(e) => {
        const next = Number.parseInt(e.target.value, 10);
        onChange(Number.isNaN(next) || next < 1 ? 1 : next);
      }}
    />
  );
}

export default QuantityInput;
