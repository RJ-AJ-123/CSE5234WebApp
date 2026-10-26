import { BrowserRouter } from 'react-router-dom';
import AppLayout from './components/layout/AppLayout';
import CheckoutProvider from './context/CheckoutContext';
import ProductsProvider from './context/ProductsContext';
import AppRoutes from './router/AppRoutes';

function App() {
  return (
    <BrowserRouter>
      <ProductsProvider>
        <CheckoutProvider>
          <AppLayout>
            <AppRoutes />
          </AppLayout>
        </CheckoutProvider>
      </ProductsProvider>
    </BrowserRouter>
  );
}

export default App;
