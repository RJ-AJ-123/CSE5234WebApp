import bunnyPair from '../../assets/brand/pixel-bunny-pair.png';
import star from '../../assets/brand/pixel-star.png';
import '../../styles/hero.css';

function StoreHero() {
  return (
    <section className="store-hero" aria-label="Welcome to CSE 5234 Store">
      <div className="store-hero-copy">
        <p className="store-hero-title">
          <span>GOOD MUSIC</span>{' '}
          <span>BRIGHTER DAYS</span>
        </p>
        <p className="store-hero-subtitle">
          INDEPENDENT RECORDS + EVERYDAY MERCH.
        </p>
      </div>
      <div className="store-hero-art" aria-hidden="true">
        <img
          className="store-hero-star store-hero-star-left pixel-art"
          src={star}
          alt=""
          width="1254"
          height="1254"
        />
        <img
          className="store-hero-mascot pixel-art"
          src={bunnyPair}
          alt=""
          width="1536"
          height="1024"
        />
        <img
          className="store-hero-star store-hero-star-right pixel-art"
          src={star}
          alt=""
          width="1254"
          height="1254"
        />
      </div>
    </section>
  );
}

export default StoreHero;
