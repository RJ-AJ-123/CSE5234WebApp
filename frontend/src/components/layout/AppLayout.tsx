import { Link, NavLink } from 'react-router-dom';
import bunnyPair from '../../assets/brand/pixel-bunny-pair.png';
import type { AppLayoutProps } from '../../models/componentProps';
import { PATHS } from '../../router/paths';
import '../../styles/navbar.css';
import CartWidget from '../cart/CartWidget';

function AppLayout({ children }: AppLayoutProps) {
  return (
    <>
      <header className="site-header">
        <Link className="site-brand" to={PATHS.purchase}>
          <img
            className="site-brand-mascots pixel-art"
            src={bunnyPair}
            alt=""
            width="104"
            height="64"
          />
          <span className="site-brand-name">CSE 5234 STORE</span>
        </Link>
        <nav className="site-nav" aria-label="Store navigation">
          <NavLink className="site-nav-shop" to={PATHS.purchase} end>
            SHOP
          </NavLink>
          <span className="site-nav-divider" aria-hidden="true" />
          <CartWidget />
        </nav>
      </header>
      {children}
    </>
  );
}

export default AppLayout;
