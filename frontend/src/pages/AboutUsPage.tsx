import WindowPanel from '../components/layout/WindowPanel';
import '../styles/info-page.css';

function AboutUsPage() {
  return (
    <main className="info-page">
      <WindowPanel title="ABOUT US" headingId="about-heading" headingLevel="h1">
        <div className="info-page-content">
          {/* Add company introduction and team information here. */}
        </div>
      </WindowPanel>
    </main>
  );
}

export default AboutUsPage;
