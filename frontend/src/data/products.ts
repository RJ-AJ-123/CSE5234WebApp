import type { Product } from '../models/types';

export const PRODUCTS: Product[] = [
  {
    id: 'p1',
    name: 'Wireless Mouse',
    price: 24.99,
    categoryId: 'input-devices',
    description:
      'A compact mouse that connects over a 2.4 GHz USB receiver, with a quiet click and a smooth optical sensor. It runs for months on a single AA battery.',
    imageUrl: '/images/placeholder1.png',
  },
  {
    id: 'p2',
    name: 'Mechanical Keyboard',
    price: 89.99,
    categoryId: 'input-devices',
    description:
      'A full-size keyboard with tactile mechanical switches and white backlighting. Its solid build and detachable USB-C cable make it ready for long typing sessions.',
    imageUrl: '/images/placeholder2.png',
  },
  {
    id: 'p3',
    name: 'USB-C Hub',
    price: 34.5,
    categoryId: 'accessories',
    description:
      'Turns one USB-C port into HDMI, two USB-A ports, an SD card reader and pass-through charging. Its slim aluminum body fits easily in a laptop bag.',
    imageUrl: '/images/placeholder3.png',
  },
  {
    id: 'p4',
    name: 'Noise-Cancelling Headphones',
    price: 149.0,
    categoryId: 'audio',
    description:
      'Over-ear headphones with active noise cancelling that quiets trains, offices and airplanes. Up to 30 hours of battery life and soft cushions for all-day comfort.',
    imageUrl: '/images/placeholder4.png',
  },
  {
    id: 'p5',
    name: 'Laptop Stand',
    price: 39.95,
    categoryId: 'accessories',
    description:
      'An adjustable aluminum stand that raises your laptop to eye level for better posture. It folds flat for travel, and its open design keeps your laptop cool.',
    imageUrl: '/images/placeholder5.png',
  },
];
