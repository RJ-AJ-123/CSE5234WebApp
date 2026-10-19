import type { ReactNode } from 'react';
import '../../styles/window-panel.css';

interface WindowPanelProps {
  title: string;
  headingId: string;
  headingLevel?: 'h1' | 'h2';
  className?: string;
  children: ReactNode;
}

function WindowPanel({
  title,
  headingId,
  headingLevel: Heading = 'h2',
  className = '',
  children,
}: WindowPanelProps) {
  return (
    <section className={`window-panel ${className}`} aria-labelledby={headingId}>
      <header className="window-panel-titlebar">
        <Heading id={headingId}>{title}</Heading>
        <span className="window-panel-close" aria-hidden="true">[ × ]</span>
      </header>
      <div className="window-panel-body">{children}</div>
    </section>
  );
}

export default WindowPanel;
