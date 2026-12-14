import bunnyPair from '../../assets/brand/pixel-bunny-pair.png';
import collectibles from '../../assets/brand/pixel-collectibles-frame.png';
import { Link } from 'react-router-dom';
import { LuArrowDown, LuArrowRight } from 'react-icons/lu';
import type { StoreHeroProps } from '../../models/componentProps';
import '../../styles/hero.css';

// Each viewport shows one existing sprite; CSS positions them independently
// across the hero rather than treating the collection as a single picture.
const keepsakes = [
  { name: 'record', viewBox: '0 0 512 365' },
  { name: 'console', viewBox: '1090 0 446 350' },
  { name: 'cassette', viewBox: '0 365 470 310' },
  { name: 'cards', viewBox: '1110 355 426 320' },
  { name: 'jacket', viewBox: '0 680 512 344' },
  { name: 'controller', viewBox: '1010 680 526 344' },
];

function StoreHero({ shopLink }: StoreHeroProps) {
  return (
    <section className="store-hero" aria-label="Welcome to Tessera">
      <div className="store-hero-copy">
        <p className="store-hero-title">
          <span>PIECES THAT</span>{' '}
          <span>MAKE YOU</span>
        </p>
        <p className="store-hero-subtitle">
          Vintage finds, records, games &amp; collectibles
        </p>
        {shopLink ? (
          // Home page: send the visitor to the full catalog.
          <Link className="store-hero-link" to={shopLink}>
            Browse the shelf <LuArrowRight aria-hidden="true" focusable="false" />
          </Link>
        ) : (
          <a className="store-hero-link" href="#catalog">
            Browse the shelf <LuArrowDown aria-hidden="true" focusable="false" />
          </a>
        )}
      </div>
      <div className="store-hero-art" aria-hidden="true">
        {keepsakes.map(({ name, viewBox }) => (
          <svg
            key={name}
            className={`store-hero-keepsake store-hero-keepsake--${name}`}
            viewBox={viewBox}
            aria-hidden="true"
            focusable="false"
          >
            <image href={collectibles} width="1536" height="1024" />
          </svg>
        ))}
        <img
          className="store-hero-mascot pixel-art"
          src={bunnyPair}
          alt=""
          width="1536"
          height="1024"
        />
      </div>
    </section>
  );
}

export default StoreHero;
