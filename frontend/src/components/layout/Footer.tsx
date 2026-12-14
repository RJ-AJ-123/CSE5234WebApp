import { Link } from 'react-router-dom';
import { LuArrowUp } from 'react-icons/lu';
import stitchedHeart from '../../assets/brand/pixel-stitched-heart.png';
import { useProducts } from '../../context/useProducts';
import { PATHS, categoryPath } from '../../router/paths';
import '../../styles/footer.css';

const copyrightYear = new Date().getFullYear();

function Footer() {
  const { categories } = useProducts();

  return (
    <footer className="site-footer">
      <div className="site-footer-main">
        <div className="site-footer-identity">
          <Link className="site-footer-brand" to={PATHS.home}>
            <img className="pixel-art" src={stitchedHeart} alt="" width="72" height="72" />
            <span>TESSERA</span>
          </Link>
          <p>Pieces that make you.</p>
        </div>
        <nav className="site-footer-nav" aria-label="Footer navigation">
          <div className="site-footer-column">
            <h2 className="site-footer-heading">Shop</h2>
            <ul>
              <li>
                <Link to={PATHS.purchase}>All products</Link>
              </li>
              {categories.map((category) => (
                <li key={category.id}>
                  <Link to={categoryPath(category.id)}>{category.name}</Link>
                </li>
              ))}
            </ul>
          </div>
          <div className="site-footer-column">
            <h2 className="site-footer-heading">About</h2>
            <ul>
              <li>
                <Link to={PATHS.home}>Home</Link>
              </li>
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
        <p>&copy; {copyrightYear} Tessera.</p>
        <p>Made for kindred spirits with a mind of their own.</p>
      </div>
    </footer>
  );
}

export default Footer;
