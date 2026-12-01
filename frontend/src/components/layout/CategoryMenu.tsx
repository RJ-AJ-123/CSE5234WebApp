import { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { LuMenu } from 'react-icons/lu';
import { useProducts } from '../../context/useProducts';
import { PATHS, categoryPath } from '../../router/paths';
import '../../styles/category-menu.css';

function CategoryMenu() {
  const { products, categories } = useProducts();
  const categoryCounts = new Map(
    categories.map((category) => [
      category.id,
      products.filter((product) => product.categoryId === category.id).length,
    ]),
  );
  const [isOpen, setIsOpen] = useState(false);
  const menuRef = useRef<HTMLDivElement>(null);
  const triggerRef = useRef<HTMLButtonElement>(null);

  // Close on a click outside the menu or on Escape.
  useEffect(() => {
    if (!isOpen) return;

    const handlePointerDown = (event: PointerEvent) => {
      if (!menuRef.current?.contains(event.target as Node)) setIsOpen(false);
    };
    const handleKeyDown = (event: KeyboardEvent) => {
      if (event.key === 'Escape') {
        setIsOpen(false);
        triggerRef.current?.focus();
      }
    };

    document.addEventListener('pointerdown', handlePointerDown);
    document.addEventListener('keydown', handleKeyDown);
    return () => {
      document.removeEventListener('pointerdown', handlePointerDown);
      document.removeEventListener('keydown', handleKeyDown);
    };
  }, [isOpen]);

  const close = () => setIsOpen(false);

  // Nothing to browse until the inventory service returns categories.
  if (categories.length === 0) return null;

  return (
    <div className="category-menu" ref={menuRef}>
      <button
        ref={triggerRef}
        className="category-menu-trigger"
        type="button"
        aria-expanded={isOpen}
        aria-controls="category-menu-list"
        onClick={() => setIsOpen((open) => !open)}
      >
        <LuMenu aria-hidden="true" focusable="false" />
        <span className="category-menu-label">Categories</span>
      </button>
      {isOpen && (
        <ul className="category-menu-list" id="category-menu-list">
          <li>
            <Link to={PATHS.purchase} onClick={close}>All products</Link>
          </li>
          {categories.map((category) => (
            <li key={category.id}>
              <Link to={categoryPath(category.id)} onClick={close}>
                {category.name} ({categoryCounts.get(category.id)})
              </Link>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}

export default CategoryMenu;
