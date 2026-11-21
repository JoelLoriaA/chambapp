import { AppRoutes } from '@/routes/AppRoutes';
import { SessionProvider } from '@/stores/SessionProvider';

export const App = () => (
  <SessionProvider>
    <AppRoutes />
  </SessionProvider>
);
