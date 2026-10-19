import WindowPanel from '../components/layout/WindowPanel';
import '../styles/info-page.css';
import '../styles/contact-page.css';

function ContactUsPage() {
  return (
    <main className="info-page">
      <WindowPanel title="CONTACT US" headingId="contact-heading" headingLevel="h1">
        <div className="info-page-content contact-content">
          <section aria-labelledby="contact-support-heading">
            <h2 id="contact-support-heading">CUSTOMER SUPPORT</h2>
            <p className="contact-intro">
              For returns, order issues, or product assistance, please contact our Customer Support Team.
              Include your order number so we can help you with your request.
            </p>
            <address className="contact-details">
              <p>Email: <a href="mailto:themusshop@example.com">themusshop@example.com</a></p>
              <p>Phone: <a href="tel:+16145550123">+1 (614) 555-0123</a></p>
            </address>
            <p className="contact-note">Sample contact details for this demo store.</p>
          </section>

          <section aria-labelledby="contact-faq-heading">
            <h2 id="contact-faq-heading">FAQ</h2>
            <dl className="contact-faq">
              <div>
                <dt>How do I request a return?</dt>
                <dd>
                  Email our Customer Support Team with your order number and the reason for your return,
                  such as a damaged item. We will provide return instructions. If your order has not
                  arrived, include that issue in your message so we can check the delivery.
                </dd>
              </div>
              <div>
                <dt>When will my order ship?</dt>
                <dd>Orders usually ship within 2–3 business days after order confirmation.</dd>
              </div>
              <div>
                <dt>What if my item arrives damaged?</dt>
                <dd>
                  Contact us with your order number, a description of the damage, and photos of the item.
                  Our Customer Support Team will help you with the next steps.
                </dd>
              </div>
              <div>
                <dt>How long do I have to request a return?</dt>
                <dd>
                  We accept return requests within 7 days of receiving your order. Please include your
                  order number and clearly state the reason for your return. If your order has not been
                  delivered, contact us for help; the 7-day return period starts only after you receive it.
                </dd>
              </div>
            </dl>
          </section>
        </div>
      </WindowPanel>
    </main>
  );
}

export default ContactUsPage;
