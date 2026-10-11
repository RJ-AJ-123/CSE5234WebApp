import { BrowserRouter } from 'react-router-dom';
import AppLayout from './components/layout/AppLayout';
import AppRoutes from './router/AppRoutes';

function App() {
  return (
    <BrowserRouter>
      <AppLayout>
        <AppRoutes />
      </AppLayout>
    </BrowserRouter>
  );
}

export default App;
