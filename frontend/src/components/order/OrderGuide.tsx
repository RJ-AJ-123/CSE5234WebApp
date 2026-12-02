import { useEffect, useState } from 'react';
import arrow from '../../assets/brand/checkout-guide-arrow.svg';
import holdingScarecrow from '../../assets/brand/pixel-scarecrow-arrow.png';
import happyScarecrow from '../../assets/brand/pixel-scarecrow-peace.png';

interface OrderGuideProps {
  placing: boolean;
  confirmed?: boolean;
  onComplete?: () => void;
}

export default function OrderGuide({ placing, confirmed = false, onComplete }: OrderGuideProps) {
  const [completedDots, setCompletedDots] = useState(0);

  useEffect(() => {
    if (!confirmed) return;
    // Leave each step visible, including a short pause with all four dots black.
    let step = 0;
    const timer = window.setInterval(() => {
      step += 1;
      if (step <= 4) setCompletedDots(step);
      else {
        window.clearInterval(timer);
        onComplete?.();
      }
    }, 450);
    return () => window.clearInterval(timer);
  }, [confirmed, onComplete]);

  return (
    <>
      <link rel="preload" as="image" href={happyScarecrow} />
      {placing ? (
        <div className="view-order-guide view-order-guide--placing" role="status" aria-live="polite">
          <div className="view-order-speech">
            Thank you for ordering
            {confirmed && (
              <div className="view-order-loading-dots" aria-label="Order confirmed. Opening your confirmation.">
                {[1, 2, 3, 4].map((dot) => (
                  <span key={dot} className={dot <= completedDots ? 'is-filled' : undefined} aria-hidden="true" />
                ))}
              </div>
            )}
          </div>
          <img className="view-order-happy" src={happyScarecrow} alt="" width="144" height="144" />
        </div>
      ) : (
        <div className="view-order-guide" aria-hidden="true">
          <svg className="view-order-guide-art" viewBox="0 0 320 280" focusable="false">
            <image className="view-order-guide-arrow" href={arrow} width="320" height="264" />
            <image href={holdingScarecrow} x="-8" y="155" width="168" height="112" />
          </svg>
          <p>Place your order!</p>
        </div>
      )}
    </>
  );
}
