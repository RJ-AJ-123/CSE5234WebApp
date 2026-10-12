import productImage1 from '../assets/static_image/placeholder1.png';
import productImage2 from '../assets/static_image/placeholder2.png';
import productImage3 from '../assets/static_image/placeholder3.png';
import productImage4 from '../assets/static_image/placeholder4.png';
import productImage5 from '../assets/static_image/placeholder5.png';
import type { Product } from '../models/types';

export const PRODUCTS: Product[] = [
  {
    id: 'p1',
    name: 'Wireless Mouse',
    price: 24.99,
    imageUrl: productImage1,
  },
  {
    id: 'p2',
    name: 'Mechanical Keyboard',
    price: 89.99,
    imageUrl: productImage2,
  },
  {
    id: 'p3',
    name: 'USB-C Hub',
    price: 34.5,
    imageUrl: productImage3,
  },
  {
    id: 'p4',
    name: 'Noise-Cancelling Headphones',
    price: 149.0,
    imageUrl: productImage4,
  },
  {
    id: 'p5',
    name: 'Laptop Stand',
    price: 39.95,
    imageUrl: productImage5,
  },
];
