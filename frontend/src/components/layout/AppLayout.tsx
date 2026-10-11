import { Link } from 'react-router-dom';
import type { AppLayoutProps } from '../../models/componentProps';
import { PATHS } from '../../router/paths';

function AppLayout({ children }: AppLayoutProps) {
  return (
    <>
      <header>
        <Link to={PATHS.purchase}>CSE 5234 Store</Link>
      </header>
      {children}
    </>
  );
}

export default AppLayout;
