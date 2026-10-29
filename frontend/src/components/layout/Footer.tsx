import { Link } from 'react-router-dom';
import { LuArrowUp } from 'react-icons/lu';
import scarecrow from '../../assets/brand/pixel-scarecrow.png';
import { useProducts } from '../../context/useProducts';
import { PATHS, productPath } from '../../router/paths';
import '../../styles/footer.css';

const copyrightYear = new Date().getFullYear();

function Footer() {
  const featuredProducts = useProducts().products.slice(0, 3);

  return (
    <footer className="site-footer">
      <div className="site-footer-main">
        <div className="site-footer-identity">
          <Link className="site-footer-brand" to={PATHS.purchase}>
            <img className="pixel-art" src={scarecrow} alt="" width="48" height="48" />
            <span>CSE 5234 STORE</span>
          </Link>
          <p>A little character. Something for your shelf.</p>
        </div>
        <nav className="site-footer-nav" aria-label="Footer navigation">
          <div className="site-footer-column">
            <h2 className="site-footer-heading">Shop</h2>
            <ul>
              <li>
                <Link to={PATHS.purchase}>All products</Link>
              </li>
              {featuredProducts.map((product) => (
                <li key={product.id}>
                  <Link to={productPath(product.id)}>{product.name}</Link>
                </li>
              ))}
            </ul>
          </div>
          <div className="site-footer-column">
            <h2 className="site-footer-heading">About</h2>
            <ul>
              <li>
                <Link to={PATHS.aboutUs}>About us</Link>
              </li>
            </ul>
          </div>
          <div className="site-footer-column">
            <h2 className="site-footer-heading">Help</h2>
            <ul>
              <li>
                <Link to={PATHS.contactUs}>Contact us</Link>
              </li>
              <li>
                <a href="#site-top">
                  Back to top
                  <LuArrowUp aria-hidden="true" focusable="false" />
                </a>
              </li>
            </ul>
          </div>
        </nav>
      </div>
      <div className="site-footer-bottom">
        <p>&copy; {copyrightYear} CSE 5234 Store.</p>
        <p>Created for CSE 5234 · Educational project</p>
      </div>
    </footer>
  );
}

export default Footer;
