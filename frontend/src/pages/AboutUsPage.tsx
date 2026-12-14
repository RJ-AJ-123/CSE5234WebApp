import WindowPanel from '../components/layout/WindowPanel';
import { EXECUTIVES } from '../data/executives';
import '../styles/info-page.css';
import '../styles/about-page.css';

const PROFILE_FIELDS = [
  { key: 'jobTitle', label: 'Job title' },
  { key: 'email', label: 'Email' },
  { key: 'education', label: 'Education' },
  { key: 'experience', label: 'Experience' },
  { key: 'passion', label: 'Passion' },
] as const;

function AboutUsPage() {
  return (
    <main className="info-page">
      <WindowPanel title="ABOUT US" headingId="about-heading" headingLevel="h1">
        <div className="info-page-content about-content">
          <section className="about-section" aria-labelledby="about-mission-heading">
            <h2 id="about-mission-heading">OUR MISSION</h2>
            <p>
              We give rare, secondhand finds a new home. From vintage clothing and old records to games,
              jewelry, and other niche collectibles, we bring together items that reflect the cultures
              and interests people love. We source these pieces from the resale market and offer them
              at fair, reasonable prices in one place that is easy to browse.
            </p>
          </section>

          <section className="about-section" aria-labelledby="about-vision-heading">
            <h2 id="about-vision-heading">OUR VISION</h2>
            <p>
              Our vision is a safe, trusted place for every niche-culture enthusiast to discover and
              collect the things they love. We want to make hard-to-find items more accessible and keep
              them circulating among people who appreciate them. In the future, we hope to introduce
              member-to-member trading and personal storefronts, giving more collectors a place to
              both buy and sell.
            </p>
          </section>

          <section className="about-section" aria-labelledby="about-strategy-heading">
            <h2 id="about-strategy-heading">OUR STRATEGY</h2>
            <p>
              We will start with a curated store where our team sources and sells secondhand goods,
              focusing on fair pricing, clear product information, and customer support. As we build
              trust and grow our community, our goal is to develop the store into a marketplace where
              individuals can open their own shops, list their finds, and trade with other enthusiasts.
            </p>
          </section>

          <section className="about-section" aria-labelledby="about-team-heading">
            <h2 id="about-team-heading">MEET OUR EXECUTIVES</h2>
            <p className="about-team-note">
              Our leadership team is fictional: this is a demo store, and these profiles are sample data.
            </p>
            <ul className="executive-grid">
              {EXECUTIVES.map((member, index) => {
                const displayName = member.name || `Team Member ${index + 1}`;

                return (
                  <li key={member.id} className="executive-card">
                    {member.imageUrl ? (
                      <img
                        className="executive-photo pixel-art"
                        src={member.imageUrl}
                        alt={`Mascot avatar for ${displayName}`}
                        width="256"
                        height="256"
                        loading="lazy"
                      />
                    ) : (
                      <div className="executive-photo executive-photo-placeholder">
                        PHOTO
                      </div>
                    )}
                    <h3>{displayName}</h3>
                    <dl className="executive-details">
                      {PROFILE_FIELDS.map(({ key, label }) => (
                        <div key={key}>
                          <dt>{label}</dt>
                          <dd>
                            {key === 'email' && member.email ? (
                              <a href={`mailto:${member.email}`}>{member.email}</a>
                            ) : (
                              member[key] || <span className="executive-placeholder">To be added</span>
                            )}
                          </dd>
                        </div>
                      ))}
                    </dl>
                  </li>
                );
              })}
            </ul>
          </section>
        </div>
      </WindowPanel>
    </main>
  );
}

export default AboutUsPage;
