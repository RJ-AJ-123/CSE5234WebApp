import { useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { LuArrowRight } from 'react-icons/lu';
import ProductsStatusMessage from '../components/purchase/ProductsStatusMessage';
import QuantityInput from '../components/purchase/QuantityInput';
import { useCheckout } from '../context/useCheckout';
import { useProducts } from '../context/useProducts';
import { CATEGORIES } from '../data/categories';
import { PATHS, categoryPath } from '../router/paths';
import '../styles/products.css';
import '../styles/product-detail.css';

function ProductDetailPage() {
  const { productId } = useParams();
  const navigate = useNavigate();
  const { cart, addToCart, isPlacingOrder } = useCheckout();
  const { products, status, retry } = useProducts();
  const [quantity, setQuantity] = useState(1);
  // The route reuses this component across products, so reset quantity when the product changes.
  const [quantityFor, setQuantityFor] = useState(productId);
  if (quantityFor !== productId) {
    setQuantityFor(productId);
    setQuantity(1);
  }
  const itemCount = cart.reduce((sum, item) => sum + item.quantity, 0);
  const product = products.find((p) => p.id === productId);

  if (status !== 'ready') {
    return (
      <main className="product-detail-page">
        <Link className="product-detail-back" to={PATHS.purchase}>
          ← Back to shop
        </Link>
        <ProductsStatusMessage status={status} onRetry={retry} />
      </main>
    );
  }

  if (!product) {
    return (
      <main className="product-detail-page">
        <Link className="product-detail-back" to={PATHS.purchase}>
          ← Back to shop
        </Link>
        <h1 className="product-detail-name">Product not found</h1>
        <p>We couldn&apos;t find that product. It may have been removed.</p>
      </main>
    );
  }

  const category = CATEGORIES.find((c) => c.id === product.categoryId);
  const inputId = `detail-qty-${product.id}`;

  return (
    <main className="product-detail-page">
      <Link className="product-detail-back" to={PATHS.purchase}>
        ← Back to shop
      </Link>
      <article className="product-detail">
        <div className="product-detail-artwork halftone-filter">
          {product.imageUrl ? (
            <img
              className="product-detail-image"
              src={product.imageUrl}
              alt={product.name}
              width={480}
              height={480}
            />
          ) : (
            <span className="product-card-image-placeholder">No image yet</span>
          )}
        </div>
        <div className="product-detail-info">
          {category && (
            <Link className="product-detail-category" to={categoryPath(category.id)}>
              {category.name}
            </Link>
          )}
          <h1 className="product-detail-name">{product.name}</h1>
          <p className="product-detail-price">${product.price.toFixed(2)}</p>
          <p className="product-detail-description">{product.description}</p>
          <div className="product-detail-quantity">
            <label htmlFor={inputId}>Quantity</label>
            <QuantityInput id={inputId} value={quantity} onChange={setQuantity} />
          </div>
          <button
            className="product-card-add product-detail-add"
            type="button"
            onClick={() => addToCart(product.id, quantity)}
            disabled={isPlacingOrder}
          >
            Add to Cart
          </button>
        </div>
      </article>
      <div className="purchase-checkout product-detail-checkout">
        <p>Items in cart: <strong>{itemCount}</strong></p>
        <button
          className="purchase-next"
          type="button"
          onClick={() => navigate(PATHS.paymentEntry)}
        >
          Checkout
          <LuArrowRight aria-hidden="true" focusable="false" />
        </button>
      </div>
    </main>
  );
}

export default ProductDetailPage;
