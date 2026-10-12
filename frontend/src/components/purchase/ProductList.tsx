import type { ProductListProps } from '../../models/componentProps';
import '../../styles/products.css';
import ProductCard from './ProductCard';

function ProductList({ products, onAddToCart }: ProductListProps) {
  return (
    <ul className="product-grid" aria-label="Products">
      {products.map((product) => (
        <ProductCard
          key={product.id}
          product={product}
          onAddToCart={onAddToCart}
        />
      ))}
    </ul>
  );
}

export default ProductList;
