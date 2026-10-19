import { Link, NavLink } from 'react-router-dom';
import scarecrow from '../../assets/brand/pixel-scarecrow.png';
import type { AppLayoutProps } from '../../models/componentProps';
import { PATHS } from '../../router/paths';
import '../../styles/navbar.css';
import CartWidget from '../cart/CartWidget';
import CategoryMenu from './CategoryMenu';
import Footer from './Footer';
import ScrollToTop from './ScrollToTop';
import SearchBox from './SearchBox';

function AppLayout({ children }: AppLayoutProps) {
  return (
    <>
      <ScrollToTop />
      <header className="site-header" id="site-top" tabIndex={-1}>
        <Link className="site-brand" to={PATHS.purchase}>
          <img
            className="site-brand-mascots pixel-art"
            src={scarecrow}
            alt=""
            width="64"
            height="64"
          />
          <span className="site-brand-name">CSE 5234 STORE</span>
        </Link>
        <CategoryMenu />
        <SearchBox />
        <nav className="site-nav" aria-label="Store navigation">
          <NavLink className="site-nav-link" to={PATHS.purchase} end>
            SHOP
          </NavLink>
          <NavLink className="site-nav-link" to={PATHS.aboutUs}>
            ABOUT US
          </NavLink>
          <NavLink className="site-nav-link" to={PATHS.contactUs}>
            CONTACT US
          </NavLink>
          <span className="site-nav-divider" aria-hidden="true" />
          <CartWidget />
        </nav>
      </header>
      {children}
      <Footer />
    </>
  );
}

export default AppLayout;
