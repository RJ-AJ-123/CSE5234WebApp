import { Link } from 'react-router-dom';
import { LuArrowUp } from 'react-icons/lu';
import scarecrow from '../../assets/brand/pixel-scarecrow.png';
import { PATHS } from '../../router/paths';
import '../../styles/footer.css';

const copyrightYear = new Date().getFullYear();

function Footer() {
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
          <Link to={PATHS.purchase}>Shop all products</Link>
          <a href="#site-top">
            Back to top
            <LuArrowUp aria-hidden="true" focusable="false" />
          </a>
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
