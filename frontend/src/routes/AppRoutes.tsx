import { BrowserRouter, Route, Routes } from 'react-router-dom';
import { AdminHomePage } from '@/pages/AdminHomePage/AdminHomePage';
import { AvailableServiceRequestPage } from '@/pages/AvailableServiceRequestPage/AvailableServiceRequestPage';
import { AvailableServiceRequestsPage } from '@/pages/AvailableServiceRequestsPage/AvailableServiceRequestsPage';
import { CancelServicePlaceholderPage } from '@/pages/CancelServicePlaceholderPage/CancelServicePlaceholderPage';
import { ClientHomePage } from '@/pages/ClientHomePage/ClientHomePage';
import { ClientServiceTrackingPage } from '@/pages/ClientServiceTrackingPage/ClientServiceTrackingPage';
import { HomePage } from '@/pages/HomePage/HomePage';
import { LoginPage } from '@/pages/LoginPage/LoginPage';
import { MyServiceRequestsPage } from '@/pages/MyServiceRequestsPage/MyServiceRequestsPage';
import { MyServicesPage } from '@/pages/MyServicesPage/MyServicesPage';
import { PendingProviderProfilesPage } from '@/pages/PendingProviderProfilesPage/PendingProviderProfilesPage';
import { ProviderProfileReviewPage } from '@/pages/ProviderProfileReviewPage/ProviderProfileReviewPage';
import { ProviderServicesPage } from '@/pages/ProviderServicesPage/ProviderServicesPage';
import { ProviderServiceTrackingPage } from '@/pages/ProviderServiceTrackingPage/ProviderServiceTrackingPage';
import { PublishServiceRequestPage } from '@/pages/PublishServiceRequestPage/PublishServiceRequestPage';
import { RegisterPage } from '@/pages/RegisterPage/RegisterPage';
import { RegisterServiceProviderPage } from '@/pages/RegisterServiceProviderPage/RegisterServiceProviderPage';
import { ServiceCategoriesPage } from '@/pages/ServiceCategoriesPage/ServiceCategoriesPage';
import { ServiceRequestRepliesPage } from '@/pages/ServiceRequestRepliesPage/ServiceRequestRepliesPage';
import { ServiceProviderHomePage } from '@/pages/ServiceProviderHomePage/ServiceProviderHomePage';
import { RequireRole } from '@/routes/RequireRole';
import { RequireSession } from '@/routes/RequireSession';
import { RoleLayout } from '@/routes/RoleLayout';

export const AppRoutes = () => (
  <BrowserRouter>
    <Routes>
      <Route path="/" element={<HomePage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route path="/register/service-provider" element={<RegisterServiceProviderPage />} />
      <Route element={<RequireSession />}>
        <Route element={<RoleLayout />}>
          <Route element={<RequireRole allowedRole="CLIENT" />}>
            <Route path="/client/service-requests/new" element={<PublishServiceRequestPage />} />
            <Route path="/client/service-requests" element={<MyServiceRequestsPage />} />
            <Route path="/client/service-requests/:id/replies" element={<ServiceRequestRepliesPage />} />
            <Route path="/client/services" element={<MyServicesPage />} />
            <Route path="/client/services/:id/tracking" element={<ClientServiceTrackingPage />} />
            <Route path="/client/*" element={<ClientHomePage />} />
          </Route>
          <Route element={<RequireRole allowedRole="SERVICE_PROVIDER" />}>
            <Route
              path="/service-provider/available-requests"
              element={<AvailableServiceRequestsPage />}
            />
            <Route
              path="/service-provider/available-requests/:id"
              element={<AvailableServiceRequestPage />}
            />
            <Route path="/service-provider/services" element={<ProviderServicesPage />} />
            <Route
              path="/service-provider/services/:id/tracking"
              element={<ProviderServiceTrackingPage />}
            />
            <Route path="/service-provider/*" element={<ServiceProviderHomePage />} />
          </Route>
          <Route element={<RequireRole allowedRole="ADMIN" />}>
            <Route path="/admin/service-categories" element={<ServiceCategoriesPage />} />
            <Route path="/admin/provider-profiles" element={<PendingProviderProfilesPage />} />
            <Route path="/admin/provider-profiles/:id" element={<ProviderProfileReviewPage />} />
            <Route path="/admin/*" element={<AdminHomePage />} />
          </Route>
          <Route path="/cancel-service/:id" element={<CancelServicePlaceholderPage />} />
        </Route>
      </Route>
    </Routes>
  </BrowserRouter>
);
