import type { ProductListProps } from '../../models/componentProps';
import ProductCard from './ProductCard';

function ProductList({ products, onAddToCart }: ProductListProps) {
  return (
    <ul>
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
