import type { ProductCardProps } from '../../models/componentProps';

function ProductCard({ product }: ProductCardProps) {
  return (
    <li>
      <h2>{product.name}</h2>
      <p>${product.price.toFixed(2)}</p>
    </li>
  );
}

export default ProductCard;
