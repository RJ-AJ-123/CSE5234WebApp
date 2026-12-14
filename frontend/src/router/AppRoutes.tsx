import { Navigate, Route, Routes } from 'react-router-dom';
import AboutUsPage from '../pages/AboutUsPage';
import ContactUsPage from '../pages/ContactUsPage';
import HomePage from '../pages/HomePage';
import PaymentEntryPage from '../pages/PaymentEntryPage';
import ProductDetailPage from '../pages/ProductDetailPage';
import PurchasePage from '../pages/PurchasePage';
import SellerPage from '../pages/SellerPage';
import ShippingEntryPage from '../pages/ShippingEntryPage';
import ViewConfirmationPage from '../pages/ViewConfirmationPage';
import ViewOrderPage from '../pages/ViewOrderPage';
import { PATHS } from './paths';

function AppRoutes() {
  return (
    <Routes>
      <Route path={PATHS.home} element={<HomePage />} />
      <Route path={PATHS.purchase} element={<PurchasePage />} />
      <Route path={PATHS.product} element={<ProductDetailPage />} />
      <Route path={PATHS.seller} element={<SellerPage />} />
      <Route path={PATHS.aboutUs} element={<AboutUsPage />} />
      <Route path={PATHS.contactUs} element={<ContactUsPage />} />
      <Route path={PATHS.paymentEntry} element={<PaymentEntryPage />} />
      <Route path={PATHS.shippingEntry} element={<ShippingEntryPage />} />
      <Route path={PATHS.viewOrder} element={<ViewOrderPage />} />
      <Route path={PATHS.viewConfirmation} element={<ViewConfirmationPage />} />
      <Route path="*" element={<Navigate to={PATHS.home} replace />} />
    </Routes>
  );
}

export default AppRoutes;
