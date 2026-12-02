import { useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { LuArrowRight } from 'react-icons/lu';
import AddedToCartDialog from '../components/cart/AddedToCartDialog';
import ProductsStatusMessage from '../components/purchase/ProductsStatusMessage';
import QuantityInput from '../components/purchase/QuantityInput';
import { useCheckout } from '../context/useCheckout';
import { useProducts } from '../context/useProducts';
import { PATHS, categoryPath, sellerPath } from '../router/paths';
import { sellerForProduct } from '../data/sellers';
import { stockStatus } from '../utils/stock';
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
  // Quantity from the most recent click; non-null means the confirmation dialog is open.
  const [addedQuantity, setAddedQuantity] = useState<number | null>(null);
  if (quantityFor !== productId) {
    setQuantityFor(productId);
    setQuantity(1);
    setAddedQuantity(null);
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

  const inputId = `detail-qty-${product.id}`;
  const seller = sellerForProduct(product.id);
  const stock = stockStatus(product.availableQuantity);
  const inCart = cart.find((item) => item.productId === product.id)?.quantity ?? 0;

  return (
    <main className="product-detail-page">
      <Link className="product-detail-back" to={PATHS.purchase}>
        ← Back to shop
      </Link>
      <article className="product-detail">
        <div className="product-detail-artwork">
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
          {product.categoryId && (
            <Link className="product-detail-category" to={categoryPath(product.categoryId)}>
              {product.categoryName}
            </Link>
          )}
          <h1 className="product-detail-name">{product.name}</h1>
          {seller && (
            <Link className="product-detail-seller" to={sellerPath(seller.id)}>
              <img className="product-detail-seller-avatar" src={seller.avatarUrl} alt="" width={56} height={56} />
              <span className="product-detail-seller-name">
                <span>Sold by</span>
                <strong>{seller.name}</strong>
              </span>
              <span className="product-detail-seller-visit">Visit shop <span aria-hidden="true">→</span></span>
            </Link>
          )}
          <p className="product-detail-price">${product.price.toFixed(2)}</p>
          {stock !== 'unknown' && (
            <p className={`product-detail-stock product-detail-stock--${stock}`}>
              {stock === 'out' && 'Out of stock'}
              {stock === 'low' && `Only ${product.availableQuantity} left`}
              {stock === 'in' && `In stock: ${product.availableQuantity}`}
              {inCart > 0 && (
                <span className="product-detail-in-cart">{inCart} already in your cart</span>
              )}
            </p>
          )}
          {product.description && <p className="product-detail-description">{product.description}</p>}
          <div className="product-detail-quantity">
            <label htmlFor={inputId}>Quantity</label>
            <QuantityInput id={inputId} value={quantity} onChange={setQuantity} />
          </div>
          <button
            className="product-card-add product-detail-add"
            type="button"
            onClick={() => {
              addToCart(product.id, quantity);
              setAddedQuantity(quantity);
            }}
            disabled={isPlacingOrder || stock === 'out'}
          >
            {stock === 'out' ? 'Out of Stock' : 'Add to Cart'}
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
      <AddedToCartDialog
        open={addedQuantity !== null}
        product={product}
        quantity={addedQuantity ?? 0}
        itemCount={itemCount}
        onClose={() => setAddedQuantity(null)}
        onCheckout={() => navigate(PATHS.paymentEntry)}
      />
    </main>
  );
}

export default ProductDetailPage;
