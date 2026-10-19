import { useState, type FormEvent } from 'react';
import { useLocation, useNavigate, useSearchParams } from 'react-router-dom';
import { LuSearch } from 'react-icons/lu';
import { PATHS, searchPath } from '../../router/paths';
import '../../styles/search-box.css';

function SearchBox() {
  const navigate = useNavigate();
  const { pathname } = useLocation();
  const [searchParams] = useSearchParams();
  const urlQuery = pathname === PATHS.purchase ? (searchParams.get('q') ?? '') : '';
  const [query, setQuery] = useState(urlQuery);

  // Keep the box in step with the URL (back button, category links, other pages).
  const [syncedQuery, setSyncedQuery] = useState(urlQuery);
  if (syncedQuery !== urlQuery) {
    setSyncedQuery(urlQuery);
    setQuery(urlQuery);
  }

  const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    const trimmed = query.trim();
    navigate(trimmed ? searchPath(trimmed) : PATHS.purchase);
  };

  return (
    <form className="search-box" role="search" onSubmit={handleSubmit}>
      <input
        className="search-box-input"
        type="search"
        placeholder="Search products…"
        aria-label="Search products"
        value={query}
        onChange={(event) => setQuery(event.target.value)}
      />
      <button className="search-box-button" type="submit" aria-label="Search">
        <LuSearch aria-hidden="true" focusable="false" />
      </button>
    </form>
  );
}

export default SearchBox;
