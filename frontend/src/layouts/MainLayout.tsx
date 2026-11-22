import { Outlet, useNavigate } from 'react-router-dom';
import { useSession } from '@/stores/useSession';
import styles from './MainLayout.module.css';

export const MainLayout = () => {
  const { session, logout } = useSession();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login', { replace: true });
  };

  return (
    <>
      <header className={styles.header}>
        <span className={styles.brand}>ChambApp</span>
        <div className={styles.user}>
          {session && <span>{session.email}</span>}
          <button className={styles.button} type="button" onClick={handleLogout}>
            Cerrar sesión
          </button>
        </div>
      </header>
      <Outlet />
    </>
  );
};
