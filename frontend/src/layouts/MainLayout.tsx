import { useId, useState, type KeyboardEvent } from 'react';
import { NavLink, Outlet } from 'react-router-dom';
import styles from './MainLayout.module.css';

export interface NavItem {
  to: string;
  label: string;
  icon: string;
  // Marks the item only on its exact route (used by the home of each role).
  end?: boolean;
}

interface MainLayoutProps {
  navItems: NavItem[];
  email: string | null;
  onLogout: () => void;
}

// Presentation only: the role menu comes from RoleLayout (routes/).
// Under 720 px the menu collapses behind a button that opens and closes it.
export const MainLayout = ({ navItems, email, onLogout }: MainLayoutProps) => {
  const [isMenuOpen, setIsMenuOpen] = useState(false);
  const panelId = useId();

  const closeMenu = () => setIsMenuOpen(false);

  const handleKeyDown = (event: KeyboardEvent<HTMLDivElement>) => {
    if (event.key === 'Escape') {
      closeMenu();
    }
  };

  return (
    <div className={styles.shell}>
      <header className={styles.header} onKeyDown={handleKeyDown}>
        <div className={styles.bar}>
          <span className={styles.brand}>
            <span className={`material-symbols-rounded ${styles.logo}`} aria-hidden="true">
              handyman
            </span>
            ChambApp
          </span>
          <button
            className={styles.toggle}
            type="button"
            aria-expanded={isMenuOpen}
            aria-controls={panelId}
            onClick={() => setIsMenuOpen((open) => !open)}
          >
            <span className="material-symbols-rounded" aria-hidden="true">
              {isMenuOpen ? 'close' : 'menu'}
            </span>
            Menú
          </button>
          <div id={panelId} className={isMenuOpen ? `${styles.panel} ${styles.open}` : styles.panel}>
            <nav className={styles.nav} aria-label="Menú principal">
              <ul className={styles.navList}>
                {navItems.map((item) => (
                  <li key={item.to}>
                    <NavLink
                      to={item.to}
                      end={item.end}
                      className={({ isActive }) =>
                        isActive ? `${styles.navLink} ${styles.active}` : styles.navLink
                      }
                      onClick={closeMenu}
                    >
                      <span
                        className={`material-symbols-rounded ${styles.navIcon}`}
                        aria-hidden="true"
                      >
                        {item.icon}
                      </span>
                      {item.label}
                    </NavLink>
                  </li>
                ))}
              </ul>
            </nav>
            <div className={styles.user}>
              {email !== null && (
                <span className={styles.email} title={email}>
                  <span className="material-symbols-rounded" aria-hidden="true">
                    account_circle
                  </span>
                  <span className={styles.emailText}>{email}</span>
                </span>
              )}
              <button className={styles.logout} type="button" onClick={onLogout}>
                <span className="material-symbols-rounded" aria-hidden="true">
                  logout
                </span>
                <span className={styles.logoutLabel}>Cerrar sesión</span>
              </button>
            </div>
          </div>
        </div>
      </header>
      <Outlet />
    </div>
  );
};
