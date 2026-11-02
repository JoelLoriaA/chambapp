import { EstadoSalud, useSalud } from '@/features/salud';
import { useCategorias, useRegistrarCategoria } from '@/features/categorias';
import { obtenerMensajeDeError } from '@/services/apiError';
import { useState } from 'react';

export const InicioPage = () => {
  const { data, isPending, isError, error } = useSalud();
  const categorias = useCategorias();
  const registrarCategoria = useRegistrarCategoria();
  const [nombre, setNombre] = useState('');
  const [tarifaMinima, setTarifaMinima] = useState('');
  const [tarifaMaxima, setTarifaMaxima] = useState('');
  const [porcentajeComision, setPorcentajeComision] = useState('');

  if (isPending) {
    return <p>Consultando el backend...</p>;
  }

  if (isError) {
    return <p role="alert">{obtenerMensajeDeError(error)}</p>;
  }

  return (
    <main>
      <h1>ChambApp</h1>
      <EstadoSalud salud={data} />
      <section aria-labelledby="categorias-title">
        <h2 id="categorias-title">Categorías de servicio</h2>
        {categorias.isPending && <p>Cargando categorías...</p>}
        {categorias.isError && <p role="alert">{obtenerMensajeDeError(categorias.error)}</p>}
        {categorias.data && (
          <table>
            <thead>
              <tr>
                <th>Nombre</th>
                <th>Tarifa mínima</th>
                <th>Tarifa máxima</th>
                <th>Comisión</th>
                <th>Estado</th>
              </tr>
            </thead>
            <tbody>
              {categorias.data.map((categoria) => (
                <tr key={categoria.id}>
                  <td>{categoria.nombre}</td>
                  <td>₡{categoria.tarifaMinima.toLocaleString('es-CR')}</td>
                  <td>₡{categoria.tarifaMaxima.toLocaleString('es-CR')}</td>
                  <td>{categoria.porcentajeComision}%</td>
                  <td>{categoria.activa ? 'Activa' : 'Inactiva'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
        <h3>Registrar categoría</h3>
        <form
          onSubmit={(event) => {
            event.preventDefault();
            registrarCategoria.mutate({
              nombre,
              tarifaMinima: Number(tarifaMinima),
              tarifaMaxima: Number(tarifaMaxima),
              porcentajeComision: Number(porcentajeComision),
            });
          }}
        >
          <label>
            Nombre
            <input value={nombre} onChange={(event) => setNombre(event.target.value)} required />
          </label>
          <label>
            Tarifa mínima
            <input type="number" min="0.01" value={tarifaMinima}
              onChange={(event) => setTarifaMinima(event.target.value)} required />
          </label>
          <label>
            Tarifa máxima
            <input type="number" min="0.01" value={tarifaMaxima}
              onChange={(event) => setTarifaMaxima(event.target.value)} required />
          </label>
          <label>
            Comisión (%)
            <input type="number" min="0" max="100" step="0.01" value={porcentajeComision}
              onChange={(event) => setPorcentajeComision(event.target.value)} required />
          </label>
          <button type="submit" disabled={registrarCategoria.isPending}>Crear categoría</button>
          {registrarCategoria.isError && (
            <p role="alert">{obtenerMensajeDeError(registrarCategoria.error)}</p>
          )}
          {registrarCategoria.isSuccess && <p role="status">Categoría creada correctamente.</p>}
        </form>
      </section>
    </main>
  );
};
