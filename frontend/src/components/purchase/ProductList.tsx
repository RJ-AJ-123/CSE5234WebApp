import type { ProductListProps } from '../../models/componentProps';
import ProductCard from './ProductCard';

function ProductList({ products }: ProductListProps) {
  return (
    <ul>
      {products.map((product) => (
        <ProductCard key={product.id} product={product} />
      ))}
    </ul>
  );
}

export default ProductList;
