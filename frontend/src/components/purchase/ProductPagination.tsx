import star from '../../assets/brand/pixel-star.png';
import '../../styles/pagination.css';

function ProductPagination() {
  return (
    <nav className="product-pagination" aria-label="Product pages">
      <div className="product-pagination-center">
        {/* The catalog currently fits on one page; this marks its current page. */}
        <button
          className="product-pagination-page"
          type="button"
          aria-label="Page 1 of 1"
          aria-current="page"
          aria-disabled="true"
          title="Page 1 of 1"
        >
          <img className="pixel-art" src={star} alt="" width="52" height="52" />
        </button>
      </div>
    </nav>
  );
}

export default ProductPagination;
