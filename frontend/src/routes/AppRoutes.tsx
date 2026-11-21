import { BrowserRouter, Route, Routes } from 'react-router-dom';
import { HomePage } from '@/pages/HomePage/HomePage';
import { LoginPage } from '@/pages/LoginPage/LoginPage';
import { ServiceProviderHomePage } from '@/pages/ServiceProviderHomePage/ServiceProviderHomePage';
import { RequireSession } from '@/routes/RequireSession';

// The client and admin home screens are placeholders until their use cases are built.
export const AppRoutes = () => (
  <BrowserRouter>
    <Routes>
      <Route path="/" element={<HomePage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route element={<RequireSession />}>
        <Route path="/client/*" element={<p>Inicio del Cliente</p>} />
        <Route path="/service-provider/*" element={<ServiceProviderHomePage />} />
        <Route path="/admin/*" element={<p>Inicio del Administrador de la Plataforma</p>} />
      </Route>
    </Routes>
  </BrowserRouter>
);
