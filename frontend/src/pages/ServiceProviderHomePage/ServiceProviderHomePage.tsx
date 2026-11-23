import { Link } from 'react-router-dom';

export const ServiceProviderHomePage = () => (
  <main>
    <h1>Prestador de Servicio</h1>
    <p>Estado del perfil — CU-10</p>
    <Link to="/service-provider/available-requests">Solicitudes disponibles</Link>
  </main>
);
