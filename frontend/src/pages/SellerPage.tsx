import { Link, useParams } from 'react-router-dom';
import ProductList from '../components/purchase/ProductList';
import ProductsStatusMessage from '../components/purchase/ProductsStatusMessage';
import { useProducts } from '../context/useProducts';
import { sellers } from '../data/sellers';
import { PATHS } from '../router/paths';
import '../styles/products.css';
import '../styles/seller.css';

function SellerPage() {
  const { sellerId } = useParams();
  const seller = sellers.find((entry) => entry.id === sellerId);
  const { products, status, retry } = useProducts();
  const listings = seller ? products.filter((product) => seller.productIds.includes(product.id)) : [];

  return (
    <main className="seller-page">
      <Link className="seller-back" to={PATHS.purchase}>← Back to shop</Link>
      {!seller ? (
        <section className="purchase-empty">
          <h1>Seller not found</h1>
          <p>This seller page is not available.</p>
        </section>
      ) : (
        <>
          <header className="seller-profile">
            <img className="seller-profile-portrait" src={seller.avatarUrl} alt={`${seller.name} seller portrait`} width={320} height={320} />
            <div className="seller-profile-copy">
              <p className="seller-type">{seller.type}</p>
              <h1>{seller.name}</h1>
              <p className="seller-specialty">{seller.specialty}</p>
            </div>
            <div className="seller-story">
              <h2>{seller.type === 'Personal collection' ? 'A note from the seller' : 'Behind the shop'}</h2>
              <p className="seller-bio">{seller.bio}</p>
            </div>
          </header>
          <section className="seller-listings" aria-labelledby="seller-listings-heading">
            <div className="seller-listings-heading">
              <h2 id="seller-listings-heading">On the shelf</h2>
              {status === 'ready' && <p>{listings.length} {listings.length === 1 ? 'listing' : 'listings'}</p>}
            </div>
            {status !== 'ready' ? (
              <ProductsStatusMessage status={status} onRetry={retry} />
            ) : listings.length > 0 ? (
              <ProductList products={listings} />
            ) : (
              <p className="purchase-empty">No listings from this seller right now.</p>
            )}
          </section>
        </>
      )}
    </main>
  );
}

export default SellerPage;
