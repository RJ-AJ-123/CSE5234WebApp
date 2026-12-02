/** Fictional seller profiles for the course storefront, with stable product assignments. */
export interface Seller {
  id: string;
  name: string;
  avatarUrl: string;
  type: 'Personal collection' | 'Independent shop';
  specialty: string;
  bio: string;
  productIds: string[];
}

export const sellers: Seller[] = [
  {
    id: 'maya-chen', name: 'Maya Chen', avatarUrl: '/images/sellers/maya-chen.jpg', type: 'Personal collection',
    specialty: 'Varsity layers & soft knits',
    bio: 'Roomy jackets, soft knits and pieces I reach for every autumn. A few favorites from my wardrobe, ready for their next home.',
    productIds: ['tessera-01', 'tessera-03'],
  },
  {
    id: 'sunday-archive', name: 'Sunday Archive', avatarUrl: '/images/sellers/sunday-archive.jpg', type: 'Independent shop',
    specialty: 'Denim, graphic tees & vintage clothing',
    bio: 'Faded denim and graphic tees from the 1990s and early 2000s. The kind of everyday pieces that get better with a little wear.',
    productIds: ['tessera-02', 'tessera-04', 'tessera-05'],
  },
  {
    id: 'june-and-found', name: 'June & Found', avatarUrl: '/images/sellers/june-and-found.jpg', type: 'Independent shop',
    specialty: 'Small bags & Y2K accessories',
    bio: 'Amber frames, small shoulder bags and well-worn canvas. Accessories picked for their shape, texture and a little Y2K charm.',
    productIds: ['tessera-06', 'tessera-08', 'tessera-09'],
  },
  {
    id: 'niko-park', name: 'Niko Park', avatarUrl: '/images/sellers/niko-park.jpg', type: 'Personal collection',
    specialty: 'Lockets, charms & little keepsakes',
    bio: 'I collect lockets, tiny charms and things you have to look at twice. Sharing a few pieces from my keepsake box.',
    productIds: ['tessera-07', 'tessera-10'],
  },
  {
    id: 'pocket-replay', name: 'Pocket Replay', avatarUrl: '/images/sellers/pocket-replay.jpg', type: 'Independent shop',
    specialty: 'Handheld consoles & analog electronics',
    bio: 'Handheld games, pocket cameras and cassette players. For anyone who misses real buttons and keeping a spare pair of batteries around.',
    productIds: ['tessera-11', 'tessera-12', 'tessera-13', 'tessera-14', 'tessera-15'],
  },
  {
    id: 'paper-moon-club', name: 'Paper Moon Club', avatarUrl: '/images/sellers/paper-moon-club.jpg', type: 'Independent shop',
    specialty: 'Collector cards, tiny toys & enamel pins',
    bio: 'Illustrated cards, tiny robots and arcade pins. A small collection for people who always have room for one more.',
    productIds: ['tessera-16', 'tessera-17', 'tessera-18', 'tessera-19', 'tessera-20'],
  },
];

export function sellerForProduct(productId: string): Seller | undefined {
  return sellers.find((seller) => seller.productIds.includes(productId));
}

