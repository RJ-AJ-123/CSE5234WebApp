// Base URL of the API Gateway stage, without a trailing slash. Set VITE_API_URL in .env.local.
export const API_URL = (import.meta.env.VITE_API_URL ?? '').trim().replace(/\/+$/, '');

if (!API_URL) {
  console.warn('VITE_API_URL is not set. Copy frontend/.env.example to .env.local and fill it in.');
}
