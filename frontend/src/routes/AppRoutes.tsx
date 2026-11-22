import { BrowserRouter, Route, Routes } from 'react-router-dom';
import { CancelServicePlaceholderPage } from '@/pages/CancelServicePlaceholderPage/CancelServicePlaceholderPage';
import { ClientServiceTrackingPage } from '@/pages/ClientServiceTrackingPage/ClientServiceTrackingPage';
import { HomePage } from '@/pages/HomePage/HomePage';
import { LoginPage } from '@/pages/LoginPage/LoginPage';
import { MyServiceRequestsPage } from '@/pages/MyServiceRequestsPage/MyServiceRequestsPage';
import { MyServicesPage } from '@/pages/MyServicesPage/MyServicesPage';
import { ProviderServicesPage } from '@/pages/ProviderServicesPage/ProviderServicesPage';
import { ProviderServiceTrackingPage } from '@/pages/ProviderServiceTrackingPage/ProviderServiceTrackingPage';
import { PublishServiceRequestPage } from '@/pages/PublishServiceRequestPage/PublishServiceRequestPage';
import { ServiceProviderHomePage } from '@/pages/ServiceProviderHomePage/ServiceProviderHomePage';
import { ServiceRequestRepliesPage } from '@/pages/ServiceRequestRepliesPage/ServiceRequestRepliesPage';
import { RequireSession } from '@/routes/RequireSession';

// The client and admin home screens are placeholders until their use cases are built.
// TODO (RequireRole): RequireRole does not exist yet in feature/CU-09-login. The client and
// service-provider routes are protected only with RequireSession (any logged-in role can open
// them; the backend still answers 403 to a token of another role). When RequireRole is merged,
// wrap the /client/** routes in RequireRole for CLIENT and /service-provider/** for SERVICE_PROVIDER.
export const AppRoutes = () => (
  <BrowserRouter>
    <Routes>
      <Route path="/" element={<HomePage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route element={<RequireSession />}>
        <Route path="/client/service-requests/new" element={<PublishServiceRequestPage />} />
        <Route path="/client/service-requests" element={<MyServiceRequestsPage />} />
        <Route path="/client/service-requests/:id/replies" element={<ServiceRequestRepliesPage />} />
        <Route path="/client/services" element={<MyServicesPage />} />
        <Route path="/client/services/:id/tracking" element={<ClientServiceTrackingPage />} />
        <Route path="/client/*" element={<p>Inicio del Cliente</p>} />
        <Route path="/service-provider/services" element={<ProviderServicesPage />} />
        <Route
          path="/service-provider/services/:id/tracking"
          element={<ProviderServiceTrackingPage />}
        />
        <Route path="/cancel-service/:id" element={<CancelServicePlaceholderPage />} />
        <Route path="/service-provider/*" element={<ServiceProviderHomePage />} />
        <Route path="/admin/*" element={<p>Inicio del Administrador de la Plataforma</p>} />
      </Route>
    </Routes>
  </BrowserRouter>
);
