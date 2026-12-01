import { Link, useSearchParams } from 'react-router-dom';
import { PATHS } from '../../router/paths';
import '../../styles/pagination.css';

interface ProductPaginationProps {
  currentPage: number;
  totalPages: number;
}

function ProductPagination({ currentPage, totalPages }: ProductPaginationProps) {
  const [searchParams] = useSearchParams();
  if (totalPages <= 1) return null;

  function pagePath(page: number) {
    const params = new URLSearchParams(searchParams);
    params.set('page', String(page));
    return `${PATHS.purchase}?${params.toString()}`;
  }

  return (
    <nav className="product-pagination" aria-label="Product pages">
      <div className="product-pagination-center">
        {currentPage > 1 ? (
          <Link className="product-pagination-direction" to={pagePath(currentPage - 1)} aria-label="Previous page">
            ← Previous
          </Link>
        ) : (
          <span className="product-pagination-direction" aria-disabled="true">← Previous</span>
        )}
        {Array.from({ length: totalPages }, (_, index) => index + 1).map((page) => (
          <Link
            key={page}
            className="product-pagination-page"
            to={pagePath(page)}
            aria-label={`Page ${page} of ${totalPages}`}
            aria-current={page === currentPage ? 'page' : undefined}
          >
            {page}
          </Link>
        ))}
        {currentPage < totalPages ? (
          <Link className="product-pagination-direction" to={pagePath(currentPage + 1)} aria-label="Next page">
            Next →
          </Link>
        ) : (
          <span className="product-pagination-direction" aria-disabled="true">Next →</span>
        )}
      </div>
    </nav>
  );
}

export default ProductPagination;
