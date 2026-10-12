import { Link } from 'react-router-dom';
import type { AppLayoutProps } from '../../models/componentProps';
import { PATHS } from '../../router/paths';
import CartWidget from '../cart/CartWidget';

function AppLayout({ children }: AppLayoutProps) {
  return (
    <>
      <header className="site-header">
        <Link to={PATHS.purchase}>CSE 5234 Store</Link>
        <CartWidget />
      </header>
      {children}
    </>
  );
}

export default AppLayout;
