// Base URL of the backend API, without a trailing slash. Set VITE_API_URL in .env.local.
// `npm run dev` defaults to /api, which vite.config.ts proxies to the four local services;
// a production build must set it (the API Gateway stage URL, or /api behind nginx).
const configured = import.meta.env.VITE_API_URL?.trim();
export const API_URL = (configured || (import.meta.env.DEV ? '/api' : '')).replace(/\/+$/, '');

if (!API_URL) {
  console.warn('VITE_API_URL is not set. Copy frontend/.env.example to .env.local and fill it in.');
}
