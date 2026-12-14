import { Link, NavLink } from 'react-router-dom';
import stitchedHeart from '../../assets/brand/pixel-stitched-heart.png';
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
        <Link className="site-brand" to={PATHS.home}>
          <img
            className="site-brand-mascots pixel-art"
            src={stitchedHeart}
            alt=""
            width="72"
            height="72"
          />
          <span className="site-brand-name">TESSERA</span>
        </Link>
        <CategoryMenu />
        <SearchBox />
        <nav className="site-nav" aria-label="Store navigation">
          <NavLink className="site-nav-link" to={PATHS.home} end>
            Home
          </NavLink>
          <NavLink className="site-nav-link" to={PATHS.purchase} end>
            Shop
          </NavLink>
          <NavLink className="site-nav-link" to={PATHS.aboutUs}>
            About us
          </NavLink>
          <NavLink className="site-nav-link" to={PATHS.contactUs}>
            Contact us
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
