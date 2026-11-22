import { BrowserRouter, Route, Routes } from 'react-router-dom';
import { MainLayout } from '@/layouts/MainLayout';
import { HomePage } from '@/pages/HomePage/HomePage';
import { LoginPage } from '@/pages/LoginPage/LoginPage';
import { ServiceCategoriesPage } from '@/pages/ServiceCategoriesPage/ServiceCategoriesPage';
import { ServiceProviderHomePage } from '@/pages/ServiceProviderHomePage/ServiceProviderHomePage';
import { RequireRole } from '@/routes/RequireRole';
import { RequireSession } from '@/routes/RequireSession';

// The client and admin home screens are placeholders until their use cases are built.
export const AppRoutes = () => (
  <BrowserRouter>
    <Routes>
      <Route path="/" element={<HomePage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route element={<RequireSession />}>
        <Route element={<MainLayout />}>
          <Route element={<RequireRole allowedRole="CLIENT" />}>
            <Route path="/client/*" element={<p>Inicio del Cliente</p>} />
          </Route>
          <Route element={<RequireRole allowedRole="SERVICE_PROVIDER" />}>
            <Route path="/service-provider/*" element={<ServiceProviderHomePage />} />
          </Route>
          <Route element={<RequireRole allowedRole="ADMIN" />}>
            <Route path="/admin/service-categories" element={<ServiceCategoriesPage />} />
            <Route path="/admin/*" element={<p>Inicio del Administrador de la Plataforma</p>} />
          </Route>
        </Route>
      </Route>
    </Routes>
  </BrowserRouter>
);
