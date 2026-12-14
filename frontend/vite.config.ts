import react from '@vitejs/plugin-react'
import { defineConfig, loadEnv, type ProxyOptions } from 'vite'

// Dev proxy for `npm run dev`: the same /api/* routes that nginx.local.conf serves in
// Docker, pointed at the four Spring Boot services started with `mvn spring-boot:run`.
// With VITE_API_URL=/api (the dev default) the browser only talks to the Vite server,
// so no CORS setup is needed. Override a target in .env.local, e.g.
// DEV_INVENTORY_URL=http://localhost:9081.
function service(target: string, path: string): ProxyOptions {
  return {
    target,
    changeOrigin: true,
    rewrite: (url) => url.replace(/^\/api/, ''),
    // Show which service is down instead of a bare 500 in the browser.
    configure: (proxy) => {
      proxy.on('error', (error) => {
        console.warn(`[dev proxy] ${path} -> ${target} failed: ${error.message}. Is the service running?`)
      })
    },
  }
}

// https://vite.dev/config/
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), 'DEV_')
  const inventory = env.DEV_INVENTORY_URL || 'http://localhost:8081'
  const orders = env.DEV_ORDER_URL || 'http://localhost:8080'
  const payment = env.DEV_PAYMENT_URL || 'http://localhost:8082'
  const shipping = env.DEV_SHIPPING_URL || 'http://localhost:8083'

  return {
    plugins: [react()],
    server: {
      proxy: {
        '/api/inventory-management': service(inventory, '/api/inventory-management'),
        '/api/order-processing': service(orders, '/api/order-processing'),
        '/api/payment': service(payment, '/api/payment'),
        '/api/shipping': service(shipping, '/api/shipping'),
      },
    },
  }
})
