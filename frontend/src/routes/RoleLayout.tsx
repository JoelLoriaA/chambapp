import { useNavigate } from 'react-router-dom';
import { useProviderProfile } from '@/features/provider-profile';
import { MainLayout, type NavItem } from '@/layouts/MainLayout';
import type { UserRole } from '@/stores/session.types';
import { useSession } from '@/stores/useSession';

const CLIENT_NAV_ITEMS: NavItem[] = [
  { to: '/client', label: 'Inicio', icon: 'home', end: true },
  { to: '/client/service-requests/new', label: 'Publicar solicitud', icon: 'add_circle' },
  { to: '/client/service-requests', label: 'Mis solicitudes', icon: 'receipt_long', end: true },
  { to: '/client/services', label: 'Mis servicios', icon: 'handshake' },
];

const PROVIDER_HOME_ITEM: NavItem = {
  to: '/service-provider',
  label: 'Inicio',
  icon: 'home',
  end: true,
};

const PROVIDER_AVAILABLE_REQUESTS_ITEM: NavItem = {
  to: '/service-provider/available-requests',
  label: 'Solicitudes disponibles',
  icon: 'work',
};

const PROVIDER_SERVICES_ITEM: NavItem = {
  to: '/service-provider/services',
  label: 'Servicios contratados',
  icon: 'handshake',
};

// The verification of providers (CU-10) has no route yet, so the admin menu has home and categories.
const ADMIN_NAV_ITEMS: NavItem[] = [
  { to: '/admin', label: 'Inicio', icon: 'home', end: true },
  { to: '/admin/service-categories', label: 'Categorías', icon: 'category' },
];

interface LayoutForRoleProps {
  email: string;
  onLogout: () => void;
}

// The provider sees "Solicitudes disponibles" only with an active profile, as in its home page.
// It shares the ['provider-profile'] query with ServiceProviderHomePage.
const ProviderLayout = ({ email, onLogout }: LayoutForRoleProps) => {
  const { data: profile } = useProviderProfile();
  const navItems =
    profile?.status === 'ACTIVE'
      ? [PROVIDER_HOME_ITEM, PROVIDER_AVAILABLE_REQUESTS_ITEM, PROVIDER_SERVICES_ITEM]
      : [PROVIDER_HOME_ITEM, PROVIDER_SERVICES_ITEM];

  return <MainLayout navItems={navItems} email={email} onLogout={onLogout} />;
};

const STATIC_NAV_ITEMS: Record<Exclude<UserRole, 'SERVICE_PROVIDER'>, NavItem[]> = {
  CLIENT: CLIENT_NAV_ITEMS,
  ADMIN: ADMIN_NAV_ITEMS,
};

// Container of the main layout: reads the session and builds the menu of the role.
export const RoleLayout = () => {
  const { session, logout } = useSession();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login', { replace: true });
  };

  if (!session) {
    return <MainLayout navItems={[]} email={null} onLogout={handleLogout} />;
  }

  if (session.role === 'SERVICE_PROVIDER') {
    return <ProviderLayout email={session.email} onLogout={handleLogout} />;
  }

  return (
    <MainLayout
      navItems={STATIC_NAV_ITEMS[session.role]}
      email={session.email}
      onLogout={handleLogout}
    />
  );
};
