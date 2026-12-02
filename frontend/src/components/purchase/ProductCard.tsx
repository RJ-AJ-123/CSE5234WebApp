import { Link } from 'react-router-dom';
import type { ProductCardProps } from '../../models/componentProps';
import { productPath } from '../../router/paths';
import { stockStatus } from '../../utils/stock';

function ProductCard({ product }: ProductCardProps) {
  const stock = stockStatus(product.availableQuantity);

  return (
    <li className="product-card">
      {/* Duplicate of the name link for mouse users; hidden from keyboard and screen readers. */}
      <Link
        className="product-card-artwork-link"
        to={productPath(product.id)}
        tabIndex={-1}
        aria-hidden="true"
      >
        <div className="product-card-artwork">
          {product.imageUrl ? (
            <img
              className="product-card-image"
              src={product.imageUrl}
              alt={product.name}
              width={240}
              height={240}
              loading="lazy"
              decoding="async"
            />
          ) : (
            <span className="product-card-image-placeholder">No image yet</span>
          )}
        </div>
      </Link>
      <div className="product-card-body">
        {product.categoryName && <p className="product-card-category">{product.categoryName}</p>}
        <h2 className="product-card-name">
          <Link className="product-card-name-link" to={productPath(product.id)}>
            {product.name}
          </Link>
        </h2>
        <p className="product-card-price">${product.price.toFixed(2)}</p>
        {stock !== 'unknown' && (
          <p className={`product-card-stock product-card-stock--${stock}`}>
            {stock === 'out'
              ? 'Sold out'
              : stock === 'low'
                ? `Only ${product.availableQuantity} left`
                : `${product.availableQuantity} in stock`}
          </p>
        )}
        <Link
          className="product-card-details"
          to={productPath(product.id)}
          aria-label={`View details for ${product.name}`}
        >
          View details <span aria-hidden="true">→</span>
        </Link>
      </div>
    </li>
  );
}

export default ProductCard;
