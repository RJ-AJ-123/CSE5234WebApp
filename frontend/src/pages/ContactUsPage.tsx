import WindowPanel from '../components/layout/WindowPanel';
import '../styles/info-page.css';

function ContactUsPage() {
  return (
    <main className="info-page">
      <WindowPanel title="CONTACT US" headingId="contact-heading" headingLevel="h1">
        <div className="info-page-content">
          {/* Add after-sales support contact details here. */}
        </div>
      </WindowPanel>
    </main>
  );
}

export default ContactUsPage;
