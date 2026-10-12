import { useState } from 'react';
import type { ProductCardProps } from '../../models/componentProps';
import QuantityInput from './QuantityInput';

function ProductCard({ product, onAddToCart }: ProductCardProps) {
  const [quantity, setQuantity] = useState(1);
  const inputId = `qty-${product.id}`;

  return (
    <li className="product-card">
      <div className="product-card-artwork halftone-filter">
        {product.imageUrl ? (
          <img
            className="product-card-image"
            src={product.imageUrl}
            alt={product.name}
            width={240}
            height={240}
          />
        ) : (
          <span className="product-card-image-placeholder">No image yet</span>
        )}
      </div>
      <div className="product-card-body">
        <h2 className="product-card-name">{product.name}</h2>
        <p className="product-card-price">${product.price.toFixed(2)}</p>
        <div className="product-card-quantity">
          <label htmlFor={inputId}>Quantity</label>
          <QuantityInput id={inputId} value={quantity} onChange={setQuantity} />
        </div>
        <button
          className="product-card-add"
          type="button"
          aria-label={`Add to Cart: ${product.name}`}
          onClick={() => onAddToCart(product.id, quantity)}
        >
          Add to Cart
        </button>
      </div>
    </li>
  );
}

export default ProductCard;
