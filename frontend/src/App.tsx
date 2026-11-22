import { AppRoutes } from '@/routes/AppRoutes';
import { NotificationsProvider } from '@/stores/NotificationsProvider';
import { SessionProvider } from '@/stores/SessionProvider';

export const App = () => (
  <SessionProvider>
    <NotificationsProvider>
      <AppRoutes />
    </NotificationsProvider>
  </SessionProvider>
);
