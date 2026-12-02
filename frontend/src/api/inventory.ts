import type { Product } from '../models/types';
import { ApiError, apiFetch } from './client';

const INVENTORY_PATH = '/inventory-management/inventory';

/** Item as returned by the inventory-management service. */
interface InventoryItem {
  id: string;
  name: string;
  price: number;
  availableQuantity: number;
  imageUrl?: string;
  categoryId?: string;
  category?: string;
  description?: string;
}

// The service returns image filenames; the files are served from public/images/.
function toImageUrl(imageUrl?: string): string | undefined {
  if (!imageUrl) return undefined;
  return /^https?:\/\//.test(imageUrl) ? imageUrl : `/images/${imageUrl}`;
}

function toProduct(item: InventoryItem): Product {
  return {
    id: item.id,
    name: item.name,
    price: item.price,
    // Empty when the service omits these fields; the UI then hides category and description.
    categoryId: item.categoryId ?? '',
    categoryName: item.category ?? '',
    description: item.description ?? '',
    imageUrl: toImageUrl(item.imageUrl),
    availableQuantity: item.availableQuantity,
  };
}

export async function getAllProducts(): Promise<Product[]> {
  const items = await apiFetch<InventoryItem[]>(INVENTORY_PATH, { cache: 'no-store' });
  return items.map(toProduct);
}

/** Returns null when the product does not exist. */
export async function getProductById(productId: string): Promise<Product | null> {
  try {
    const item = await apiFetch<InventoryItem>(`${INVENTORY_PATH}/items/${encodeURIComponent(productId)}`, {
      cache: 'no-store',
    });
    return toProduct(item);
  } catch (error) {
    if (error instanceof ApiError && error.status === 404) return null;
    throw error;
  }
}
