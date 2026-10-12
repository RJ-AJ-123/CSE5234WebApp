import { useState } from 'react';
import type { ProductCardProps } from '../../models/componentProps';
import QuantityInput from './QuantityInput';

function ProductCard({ product, onAddToCart }: ProductCardProps) {
  const [quantity, setQuantity] = useState(1);
  const inputId = `qty-${product.id}`;

  return (
    <li>
      <h2>{product.name}</h2>
      {product.imageUrl && (
        <img
          className="product-card-image"
          src={product.imageUrl}
          alt={product.name}
          width={160}
          height={120}
        />
      )}
      <p>${product.price.toFixed(2)}</p>
      <label htmlFor={inputId}>Quantity</label>
      <QuantityInput id={inputId} value={quantity} onChange={setQuantity} />
      <button type="button" onClick={() => onAddToCart(product.id, quantity)}>
        Add to Cart
      </button>
    </li>
  );
}

export default ProductCard;
