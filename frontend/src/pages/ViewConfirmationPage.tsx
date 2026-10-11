import { useNavigate } from 'react-router-dom';
import { PATHS } from '../router/paths';

function ViewConfirmationPage() {
  const navigate = useNavigate();

  return (
    <main>
      <h1>View Confirmation</h1>
      <div>
        <button type="button" onClick={() => navigate(PATHS.purchase)}>
          Continue Shopping
        </button>
      </div>
    </main>
  );
}

export default ViewConfirmationPage;
