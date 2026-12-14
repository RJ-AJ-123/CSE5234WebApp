import { Link } from 'react-router-dom';
import ProductList from '../components/purchase/ProductList';
import ProductsStatusMessage from '../components/purchase/ProductsStatusMessage';
import StoreHero from '../components/purchase/StoreHero';
import { useProducts } from '../context/useProducts';
import { PATHS, categoryPath } from '../router/paths';
import '../styles/products.css';
import '../styles/home-page.css';

const FEATURED_COUNT = 4;

/** Landing page at `/`: welcome, a few products from the live catalog, categories and store info. */
function HomePage() {
  const { products, categories, status, retry } = useProducts();
  // Prefer items that are in stock; the catalog order comes from the inventory service.
  const featured = products
    .filter((product) => product.availableQuantity === undefined || product.availableQuantity > 0)
    .slice(0, FEATURED_COUNT);

  return (
    <main className="purchase-page home-page">
      <StoreHero shopLink={PATHS.purchase} />

      <section className="home-section" aria-labelledby="home-featured-heading">
        <header className="purchase-heading">
          <div>
            <p className="purchase-eyebrow">Fresh on the shelf</p>
            <h1 id="home-featured-heading">Welcome to Tessera</h1>
          </div>
          <div className="purchase-heading-meta">
            <Link to={PATHS.purchase}>See all products</Link>
          </div>
        </header>
        {status !== 'ready' ? (
          <ProductsStatusMessage status={status} onRetry={retry} />
        ) : featured.length > 0 ? (
          <ProductList products={featured} />
        ) : (
          <div className="purchase-empty">
            <p>New pieces are on their way.</p>
            <Link to={PATHS.purchase}>Visit the shop</Link>
          </div>
        )}
      </section>

      {categories.length > 0 && (
        <section className="home-section" aria-labelledby="home-categories-heading">
          <h2 id="home-categories-heading" className="home-section-title">Shop by category</h2>
          <ul className="home-category-list">
            {categories.map((category) => (
              <li key={category.id}>
                <Link className="home-category-link" to={categoryPath(category.id)}>
                  {category.name}
                </Link>
              </li>
            ))}
          </ul>
        </section>
      )}

      <section className="home-section home-info" aria-label="About the store">
        <div className="home-info-card">
          <h2 className="home-section-title">Who we are</h2>
          <p>
            Tessera gives rare, secondhand finds a new home: vintage clothing, records, games and
            other collectibles at fair prices.
          </p>
          <Link to={PATHS.aboutUs}>Read our story</Link>
        </div>
        <div className="home-info-card">
          <h2 className="home-section-title">Need help?</h2>
          <p>Questions about an order, shipping or returns? Our support team is happy to help.</p>
          <Link to={PATHS.contactUs}>Contact us</Link>
        </div>
      </section>
    </main>
  );
}

export default HomePage;
