import { BrowserRouter } from 'react-router-dom';
import AppLayout from './components/layout/AppLayout';
import CheckoutProvider from './context/CheckoutContext';
import AppRoutes from './router/AppRoutes';

function App() {
  return (
    <BrowserRouter>
      <CheckoutProvider>
        <AppLayout>
          <AppRoutes />
        </AppLayout>
      </CheckoutProvider>
    </BrowserRouter>
  );
}

export default App;
