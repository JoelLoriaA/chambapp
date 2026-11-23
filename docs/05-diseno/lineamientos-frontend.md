# Lineamientos del frontend

Reglas que el grupo sigue al construir el frontend en el PC3. Parten de la guía de React del curso (arquitectura por *features*, servicios HTTP y React Query) y cada una trae un ejemplo de los casos de uso de ChambApp. El lugar del frontend en la arquitectura está en la [arquitectura](arquitectura.md): es la capa de presentación, con estereotipo `<<boundary>>`, y la "Vista Publicar solicitud" de la sección 6 es la primera pantalla que se construye con estas reglas.

El frontend usa React 19 con TypeScript estricto y Vite, Axios para las llamadas HTTP y TanStack React Query para los datos del servidor. Los pasos para levantarlo están en el [ambiente de desarrollo](../06-configuracion/ambiente-de-desarrollo.md).

## 1. Organización de carpetas

**Regla:** el primer nivel de `src/` agrupa por **dominio** (*features*), como en la guía del curso. Lo que comparten varias *features* va en carpetas globales, y las pantallas van en `pages/`.

```text
frontend/src/
├── main.tsx                      # Monta la app con el proveedor de React Query
├── App.tsx
├── index.css                     # Variables de los dos temas y clases globales (.btn, .input, .table)
├── components/                   # Globales y de presentación: Card, Alert, Badge, PageHeader,
│                                 # ActionCard, HomeHero, SummaryCard, HowItWorks
├── hooks/                        # Hooks globales sin dominio (se crea cuando haga falta)
├── layouts/                      # MainLayout (encabezado y menú; recibe los elementos por props)
├── pages/                        # Una carpeta por pantalla; juntan features
│   └── ClientHomePage/ClientHomePage.tsx
├── routes/                       # AppRoutes, RoleLayout (menú por rol), RequireSession y RequireRole
├── services/                     # Acceso al backend, compartido por todas las features
│   ├── http.service.ts           # Única instancia de Axios
│   ├── apiError.ts               # Traduce los errores del backend a un mensaje
│   ├── api.types.ts              # ErrorResponse del backend
│   └── queryClient.ts
├── stores/                       # Estado global con Context: sesión y notificaciones
├── utils/                        # Funciones puras y datos fijos: formatColones, formatDate,
│                                 # decodeJwtPayload, provinceMapBounds, cantonCenters
└── features/
    └── health/                   # Ya existe (configuración inicial)
        ├── index.ts              # API pública de la feature
        ├── api/health.service.ts
        ├── hooks/useHealth.ts
        ├── types/health.types.ts
        └── components/HealthStatus/
            ├── HealthStatus.tsx
            └── HealthStatus.module.css
```

Cada *feature* tiene las mismas subcarpetas: `api/`, `hooks/`, `types/`, `components/` y su `index.ts`. Las *features* del PC3 siguen los componentes lógicos de la [arquitectura](arquitectura.md#3-componentes-lógicos):

| *Feature* | Casos de uso | Ejemplos de lo que contiene |
|-----------|--------------|-----------------------------|
| `auth` | [CU-08](../03-casos-de-uso/CU-08-registrar-cuenta-de-cliente.md), [CU-09](../03-casos-de-uso/CU-09-iniciar-sesion.md) | `LoginForm`, `RegisterForm`, `useLogin`, `useRegisterClientAccount` |
| `provider-profile` | [CU-02](../03-casos-de-uso/CU-02-registrar-perfil-de-prestador.md) | `ProviderRegistrationForm`, `ProviderProfileStatus`, `useProviderProfile` |
| `service-requests` | [CU-01](../03-casos-de-uso/CU-01-publicar-solicitud-de-servicio.md) | `ServiceRequestForm`, `ServiceRequestList`, `useCancelServiceRequest` |
| `service-replies` | [CU-03](../03-casos-de-uso/CU-03-responder-a-solicitud-disponible.md) | `AvailableRequestList`, `ReplyForm`, `useDismissRequest` |
| `service-hiring` | [CU-04](../03-casos-de-uso/CU-04-contratar-prestador.md) | `ReplyList`, `HireSummary`, `ServiceList`, `useHireProvider` |
| `services` | [CU-05](../03-casos-de-uso/CU-05-seguir-estado-del-servicio.md) | `ServiceStatusBadge`, `ServiceProgressBar`, `useServiceTracking`, `useUpdateServiceStatus` |
| `service-categories` | [CU-11](../03-casos-de-uso/CU-11-mantener-categorias-de-servicio.md) | `ServiceCategoryForm`, `ServiceCategoryList`, `useDeactivateServiceCategory` |
| `provider-verification` | [CU-10](../03-casos-de-uso/CU-10-verificar-prestador.md) | `PendingProviderProfileList`, `ProviderProfileDetail`, `RejectionForm`, `useApproveProviderProfile`, `useRejectProviderProfile` |
| `health` | — | `HealthStatus`, `useHealth` (configuración inicial) |

Los casos de uso que no se construyeron (CU-06, CU-07, CU-12 a CU-17) tendrán su propia *feature* con el mismo patrón cuando se implementen.

**Reglas de dependencia:**

- Desde fuera de una *feature* solo se importa su `index.ts`. Lo demás es privado de la *feature*.
- Una *feature* nunca importa de otra. Las páginas (`pages/`) las juntan.
- Lo global (`components/`, `hooks/`, `services/`, `utils/`) nunca importa de una *feature*.
- `pages/` y `routes/` son contenedores y sí pueden importar de una *feature*. Ejemplo: `RoleLayout` usa `useProviderProfile` para armar el menú del Prestador de Servicio y se lo pasa a `MainLayout` por *props*.

**Ejemplo (CU-04, Contratar prestador):** `ContratarPrestadorPage` usa `features/solicitudes` para la lista de respuestas y `features/categorias` para el rango de tarifa de la categoría. Ninguna de las dos *features* sabe de la otra: si cambia cómo se muestra una categoría, `solicitudes` no se toca.

**Justificación:** igual que en el backend, la carpeta dice qué hace el sistema. El issue de un caso de uso cae en una *feature*, y el `index.ts` es la única puerta de entrada (Ley de Deméter): quien usa `solicitudes` no conoce su estructura interna, por lo que se puede reorganizar sin romper a nadie.

## 2. Responsabilidad de los componentes

**Regla:** se separan dos tipos de componentes:

| Tipo | Qué hace | Qué tiene prohibido | Dónde vive |
|------|----------|---------------------|------------|
| **Contenedor** | Obtiene los datos con hooks, maneja los estados de carga y de error, y decide qué mostrar | Dibujar detalles visuales complejos | `pages/` y, si hace falta, dentro de la *feature* |
| **Presentación** | Recibe todo por *props* y dibuja. Avisa de los eventos con *callbacks* | Llamar a la API, usar React Query o leer el Context de sesión | `components/` de la *feature* o global |

**Ejemplo real (configuración inicial):** `HomePage` es el contenedor: llama a `useHealth`, muestra "Consultando el backend..." mientras carga y el mensaje de error si falla. `HealthStatus` es de presentación: recibe `health` por *props* y solo lo dibuja.

```tsx
export const HomePage = () => {
  const { data, isPending, isError, error } = useHealth();

  if (isPending) {
    return <p>Consultando el backend...</p>;
  }

  if (isError) {
    return <p role="alert">{getErrorMessage(error)}</p>;
  }

  return (
    <main>
      <h1>ChambApp</h1>
      <HealthStatus health={data} />
    </main>
  );
};
```

**Ejemplo (CU-01, Publicar solicitud de servicio), así se va a construir en el PC3:** `PublicarSolicitudPage` (contenedor) usa `useCategoriasActivas` y `usePublicarSolicitud`. `SolicitudForm` (presentación) muestra los campos del prototipo (categoría, rango de tarifa estimada, ubicación, descripción y método de pago) y avisa con `onConfirmar(datos)` y `onCancelar()`. El formulario no sabe que existe un backend: se puede probar y reutilizar sin él.

**Cuándo se divide un componente:**

- Cuando hace dos cosas distintas (cohesión funcional: un componente, una responsabilidad).
- Cuando tiene más de unas 20 líneas de lógica antes del `return`: esa lógica se extrae a un hook (sección 4).
- Cuando una parte se repite en una lista.

**Ejemplo (CU-04):** la pantalla de contratación se divide en `ListaRespuestas`, que recorre las respuestas con `.map()` y una `key` estable (el identificador de la respuesta, nunca el índice), y `RespuestaCard`, que muestra el nombre, la fotografía de perfil, la calificación promedio y la tarifa propuesta de un prestador, como pide [RF-05](../02-requerimientos/funcionales/RF-05-contratar-prestador.md). El resumen de la contratación (prestador, categoría y tarifa propuesta) es otro componente, `ResumenContratacion`.

## 3. Estado y comunicación

**Regla:** el estado vive en el componente más bajo que lo necesita. Los datos **bajan** por *props* y los eventos **suben** por *callbacks*. Cada tipo de estado tiene un solo lugar:

| Tipo de estado | Dónde vive | Ejemplo de ChambApp |
|----------------|------------|---------------------|
| Local de la interfaz | `useState` en el componente o en un hook de formulario | Los campos de `SolicitudForm` y la categoría elegida (CU-01) |
| Del servidor | React Query (`useQuery`, `useMutation`). **Nunca se copia a `useState`** | Las categorías activas (CU-01) y el estado del servicio (CU-05) |
| Derivado | Se calcula en el render, sin estado propio | El rango de tarifa a partir de la categoría elegida (CU-01, FA-02) |
| Global | Context, **solo** para la sesión y las notificaciones | Usuario y rol después de iniciar sesión (CU-09) |

**Ejemplo de *callback* (CU-04):** `RespuestaCard` recibe `onSeleccionar(respuestaId)`. Al hacer clic, avisa a `ContratarPrestadorPage`, que guarda la respuesta elegida en su estado local y muestra `ResumenContratacion`. Si el Cliente vuelve sin confirmar (FA-01), el contenedor limpia ese estado y la lista sigue intacta, sin haber llamado al backend.

**Ejemplo de estado derivado (CU-01, FA-02):** cuando el Cliente cambia de categoría, el rango de tarifa **no** se guarda en otro `useState` sincronizado con un `useEffect`. Se busca en la lista de categorías activas en cada render:

```tsx
const categoria = categorias.find((c) => c.id === categoriaId);
// categoria?.tarifaMinima y categoria?.tarifaMaxima se muestran directo
```

Así el rango nunca puede quedar desfasado de la categoría elegida, que es el antipatrón "estado derivado duplicado" de la guía del curso.

**Estado global:** solo dos cosas van en Context, en `stores/`:

- **Sesión** (`SessionProvider` y `useSession`): el usuario, su rol (Cliente, Prestador de Servicio o Administrador de la Plataforma) y la expiración del token, después del CU-09.
- **Notificaciones** (`NotificationsProvider` y `useNotificaciones`): los avisos en pantalla, como "La solicitud SOL-0217 quedó publicada" (CU-01) o el cambio a "En camino" (CU-05).

Nada más va en Context. Si un dato viene del backend, es estado del servidor y lo maneja React Query.

## 4. Lógica reutilizable (hooks personalizados)

**Regla:** la lógica se extrae a hooks personalizados. Un hook resuelve **una sola cosa** y un componente puede usar varios. Se nombran `useAlgo`, en *camelCase*, uno por archivo.

| Hook | Problema que resuelve | Caso de uso |
|------|-----------------------|-------------|
| `useHealth` (ya existe) | Consultar el estado del backend | Configuración inicial |
| `useCategoriasActivas` | Traer las categorías activas con su rango de tarifa | CU-01, CU-03, CU-11 |
| `useSolicitudForm` | Manejar los campos del formulario y validar los obligatorios | CU-01, FA-01 |
| `usePublicarSolicitud` | Enviar la solicitud (`useMutation`) | CU-01 |
| `useEstadoServicio` | Consultar el estado del servicio | CU-05 |
| `useRegistrarEstado` | Registrar "En camino", "En ejecución" o "Completado" | CU-05 |
| `useSession` | Leer la sesión desde el Context | CU-09 |

**Ejemplo real:** `useHealth` envuelve la consulta del backend y el componente no sabe que existe React Query.

```ts
export const useHealth = () =>
  useQuery({ queryKey: ['health'], queryFn: getHealth, retry: false });
```

**Ejemplo (CU-01, FA-01):** `useSolicitudForm` valida con una función pura, `validarSolicitud(datos)`, que devuelve qué dato obligatorio falta: categoría, ubicación, descripción o método de pago. La descripción es obligatoria (máximo 500 caracteres), así que `validarSolicitud` también informa cuando falta. Como la validación es una función pura, se prueba sin React. El backend valida lo mismo (`Result.CamposInvalidos`); la validación del frontend es para avisar antes, no para proteger.

**Justificación:** cada hook tiene cohesión funcional (hace una sola cosa) y la página queda como composición de hooks, que es lo que la guía del curso hace con `TasksPage`.

## 5. Acceso al backend

**Regla:** hay **una sola capa** de acceso a la API. Los componentes nunca llaman a Axios ni a `fetch`: llaman a un hook, el hook llama al servicio de la *feature* y el servicio usa la instancia única de Axios.

```text
Componente  →  hook (React Query)  →  <feature>.service.ts  →  services/http.service.ts (Axios)  →  backend
```

- `services/http.service.ts` tiene la única instancia de Axios, con `baseURL` leída de `VITE_API_URL`, y las funciones genéricas `doGet`, `doPost` y `doPatch`. No conoce React. Se agrega `doPut` o `doDelete` cuando un caso de uso lo necesite, no antes.
- Cada *feature* tiene su `api/<feature>.service.ts`, con una función por *endpoint*.

**Ejemplo real:** `HomePage` → `useHealth` → `getHealth` → `doGet('/api/public/health')`.

```ts
export const getHealth = (): Promise<HealthResponse> =>
  doGet<HealthResponse>('/api/public/health');
```

**Tipado:** cada respuesta del backend tiene su tipo en `types/`, con **los mismos campos que el DTO** de `api.responses`. Ejemplo real: `HealthResponse` (`status`, `activeCategories`, `timestamp`) es el espejo de `HealthResponse.java`. En el PC3, `SolicitudResponse` es el espejo de la respuesta del CU-01. Los estados que el backend guarda como `enum` se tipan como tipos unión, nunca como `string` suelto:

```ts
export type EstadoServicio = 'CONFIRMADO' | 'EN_CAMINO' | 'EN_EJECUCION' | 'COMPLETADO' | 'CANCELADO';
```

**Errores:** el backend responde un `ErrorResponse` (`message`, `code`, `correlationId`, `params`). `getErrorMessage` lo convierte en el texto que se muestra, y distingue tres casos: sin respuesta ("No se pudo conectar con el servidor"), con mensaje del backend (se muestra ese mensaje) y cualquier otro error ("Ocurrió un error inesperado").

**Ejemplo (CU-01, FA-05):** si la reserva de la tarjeta se rechaza, el backend responde 400 con `RESERVA_RECHAZADA`. `PublicarSolicitudPage` muestra el mensaje del backend y vuelve a ofrecer otra tarjeta registrada o el pago en efectivo, sin perder lo que el Cliente ya escribió.

**Sesión y JWT:** el token se agrega a cada petición a `/api/private/**` con un interceptor de petición de Axios, como en el paso 11 de la guía del curso. Un interceptor de respuesta atiende el `401`: cierra la sesión y lleva al usuario a iniciar sesión ([CU-09](../03-casos-de-uso/CU-09-iniciar-sesion.md)). Ningún componente maneja el token.

**Datos del servidor:** después de una mutación, se invalida la consulta afectada con `queryClient.invalidateQueries`, en lugar de actualizar listas a mano. Ejemplo: al registrar "En camino" (CU-05), `useRegistrarEstado` invalida `['servicio', servicioId]`.

## 6. Patrones de diseño

Se aplican solo donde resuelven un problema concreto del proyecto.

### Composición: una tarjeta, varios contenidos

**Problema:** varias pantallas muestran información dentro de una tarjeta con el mismo borde, espaciado y título. Copiar ese marco en cada componente duplicaría estilos, y heredar de un componente base no existe en React.

**Solución:** el componente global `Card` (`components/Card/Card.tsx`) recibe `children` y cada pantalla decide qué va adentro. Las *props* opcionales cubren las variaciones sin heredar: un título con icono, algo a la derecha del título (por ejemplo, una insignia de estado) y la variante `outlined` o `filled`.

```tsx
interface CardProps {
  title?: string;
  icon?: string;
  aside?: ReactNode;
  highlighted?: boolean;
  variant?: CardVariant;
  children: ReactNode;
}
```

Lo reutilizan, entre otros, `ReplyForm` (CU-03), con el detalle de la solicitud, `HireSummary` (CU-04) y `SummaryCard`, el resumen de los inicios. Cambiar el aspecto de las tarjetas es un cambio en un solo archivo (Abierto/Cerrado).

### Observer: suscripción al estado del servidor (CU-05)

**Problema:** en el CU-05, cuando el Prestador de Servicio registra "En camino", el estado tiene que cambiar en todas las partes de la pantalla que lo muestran (la insignia del estado, el detalle y el historial), y el Cliente lo tiene que ver en menos de 5 segundos ([RF-06](../02-requerimientos/funcionales/RF-06-registrar-y-mostrar-estado-del-servicio.md)).

**Solución:** cada componente que usa `useEstadoServicio(servicioId)` queda **suscrito** a la consulta `['servicio', servicioId]` de React Query. Cuando `useRegistrarEstado` termina, invalida esa consulta y React Query avisa a todos los suscriptores, que se vuelven a dibujar. Ningún componente llama a otro. Del lado del Cliente, la consulta se repite cada 5 segundos (`refetchInterval: 5000`) para cumplir el plazo de RF-06.

La sesión funciona igual: `RequireSession`, el `MainLayout` y cualquier componente que use `useSession` se suscriben al Context. Cuando el interceptor detecta un `401`, la sesión se cierra una sola vez y todos reaccionan.

**Justificación:** es la Inversión de Dependencias aplicada a la interfaz: los componentes dependen de la abstracción "consulta del servicio" y no de quién la cambia. Es el mismo patrón que el backend usa con `ServicioCompletadoEvent` (sección 8 de los [lineamientos del backend](lineamientos-backend.md#observer-reaccionar-cuando-un-servicio-se-completa-cu-05)).

### Strategy: la sección de pago según el método (CU-01)

**Problema:** en el CU-01, el método de pago cambia el formulario. Con tarjeta se muestra la selección de una tarjeta registrada (paso 7); en efectivo (FA-04), no se muestra nada de tarjetas. Repartir `if (metodoPago === 'TARJETA')` por el formulario sería acoplamiento de control y obligaría a tocar el formulario si aparece otro método de pago.

**Solución:** cada método de pago es un componente con las mismas *props*, y un objeto los asocia:

```tsx
const SECCION_DE_PAGO: Record<MetodoPago, ComponentType<SeccionPagoProps>> = {
  TARJETA: SeccionPagoTarjeta,
  EFECTIVO: SeccionPagoEfectivo,
};

const SeccionPago = SECCION_DE_PAGO[metodoPago];
return <SeccionPago onCambio={onCambioPago} />;
```

El `Record` obliga a TypeScript a exigir una sección por cada valor de `MetodoPago`: si se agrega un método, la compilación falla hasta que tenga su componente. Calza con el Strategy de la comisión por método de pago de los [lineamientos del backend](lineamientos-backend.md#strategy-registrar-la-comisión-según-el-método-de-pago-rf-14), sección 8.

**El mismo recurso, para textos:** `EstadoServicioBadge` (CU-05) usa un `Record<EstadoServicio, string>` para mostrar "Confirmado", "En camino", "En ejecución", "Completado" o "Cancelado", igual que `StatusBadge` en la guía del curso.

## 7. Seguridad y privacidad

**Regla:** el frontend **no es** la frontera de seguridad: la protección real está en el backend. El frontend solo evita mostrar lo que no corresponde.

- **[RS-02](../02-requerimientos/suplementarios/RS-02-privacidad-y-retencion-de-contacto-hasta-confirmacion.md), privacidad del contacto:** el teléfono y la ubicación exacta no se "ocultan" en el frontend: **el backend no los manda** hasta que el servicio está "Confirmado" (CU-04, pasos 9 y 10). Por eso esos campos son opcionales en el tipo (`telefono?: string`) y `RespuestaCard` solo muestra lo que recibe.
- **[RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), rutas por sesión y por rol:** las rutas privadas se protegen con `RequireSession` (paso 12 de la guía del curso) y con `RequireRol`, que deja pasar solo al rol correcto: Cliente, Prestador de Servicio o Administrador de la Plataforma. Ejemplo: `/admin/categorias` (CU-11) solo la ve el Administrador. Si alguien escribe la URL a mano, el backend responde `403` igual.
- **[CU-09](../03-casos-de-uso/CU-09-iniciar-sesion.md), FA-01:** el mensaje de credenciales incorrectas es el que manda el backend, que no dice si falló el correo o la contraseña. El frontend no arma su propio mensaje.
- **Decodificar no es verificar:** el frontend puede leer el rol del JWT para decidir qué menú mostrar, pero nunca confía en eso para autorizar.
- Ninguna credencial va en el código: la URL del backend se lee de `VITE_API_URL` en `.env.local`, que no se sube.

## 8. Convenciones

| Elemento | Convención | Ejemplo |
|----------|------------|---------|
| Componentes | *PascalCase*, un componente por archivo, en su carpeta con su CSS | `HealthStatus/HealthStatus.tsx` |
| Páginas | *PascalCase* terminado en `Page` | `HomePage`, `PublicarSolicitudPage` |
| Hooks | *camelCase* que empieza con `use` | `useHealth.ts`, `useCategoriasActivas.ts` |
| Servicios | `<feature>.service.ts`, funciones con verbo | `health.service.ts` con `getHealth` |
| Tipos | `<feature>.types.ts`; las respuestas terminan en `Response` | `HealthResponse`, `SolicitudResponse` |
| Constantes | `UPPER_SNAKE_CASE` | `SECCION_DE_PAGO` |
| Idioma | Todo el código va en inglés: archivos, componentes, hooks, funciones, tipos, campos y rutas. Los textos que ve el usuario en pantalla van en español | `activeCategories`, `getErrorMessage`; en pantalla, "Categorías activas" |
| Imports | Con el alias `@/` (convención del curso), configurado en `tsconfig.app.json` y en `vite.config.ts`. Solo el `.module.css` de un componente se importa relativo | `import { useHealth } from '@/features/health';` |
| Tipos en imports | `import type` cuando solo se importa un tipo | `import type { HealthResponse } from '...';` |

- **Exportaciones nombradas**, nunca `export default`. La única excepción es `vite.config.ts`, porque Vite lo exige.
- **TypeScript estricto** (`"strict": true` escrito en `tsconfig.app.json`) y **sin `any`**. Lo que llega de afuera se tipa como `unknown` y se revisa, como hace `getErrorMessage`. Hasta las variables de ambiente están tipadas en `src/vite-env.d.ts`.
- **Colores solo en `index.css`**, como variables CSS (`--color-text`, `--color-primary`, `--color-input-bg` y las demás). Ningún `.module.css` escribe un color a mano.
- **Clases globales para lo común:** botones (`.btn`, `.btn-primary`, `.btn-secondary`, `.btn-danger`), campos (`.form`, `.field`, `.input`), tablas (`.table`, `.table-wrap`) y la página (`.page`) están en `index.css`.
- **CSS Modules para lo propio de un componente**, en un `.module.css` junto a él, solo cuando lo necesita. Así las clases propias no chocan entre componentes.
- **Dos temas, claro y oscuro**, que siguen al sistema operativo con `prefers-color-scheme`; no hay selector. El acento amarillo `#F5B31A` se usa solo como fondo con texto oscuro, porque como texto sobre blanco no cumple contraste. Todo par de texto y fondo cumple AA (4.5:1 para texto, 3:1 para bordes de controles y foco).
- **Fuentes e iconos:** DM Sans y Material Symbols se cargan desde Google Fonts en `index.html`, sin dependencias de npm. Un icono se escribe como `<span className="material-symbols-rounded" aria-hidden="true">home</span>`.
- **Orden dentro de un componente:** imports, *props*, hooks, refs, efectos, retornos tempranos y JSX.
- **Datos del servidor con React Query**, nunca con `useEffect` y `useState` a mano.
- **Puerto fijo:** Vite corre siempre en `5173` con `strictPort`. El backend solo acepta ese origen por CORS (`FRONTEND_URL`), así que si el puerto está ocupado, Vite se detiene en lugar de pasarse a otro puerto y fallar por CORS.
- **Versión de TypeScript:** se usa TypeScript 6.0, porque `typescript-eslint` todavía no es compatible con la 7.

**Antes de cada PR**, desde `frontend/`, estos dos comandos terminan sin errores ni advertencias:

```bash
npm run build
npm run lint
```

`npm run dev` no revisa los tipos; `npm run build` sí, porque corre `tsc -b` antes de compilar.

## 9. Dependencias

**Regla:** no se agregan dependencias de npm sin una decisión del grupo registrada en las [decisiones de diseño](../07-construccion/decisiones-de-diseno.md). Las dependencias del proyecto son React, React Router, Axios y TanStack React Query, más las de desarrollo (Vite, TypeScript, ESLint).

**Única excepción:** `maplibre-gl`, para el mapa de la zona aproximada en el detalle de una solicitud disponible (`RequestLocationMap`, dentro de `service-replies`). Se carga con `lazy()` solo en esa pantalla, así que no aumenta lo que descarga el resto de la aplicación. Si el mapa no carga (sin WebGL, sin internet o si falla el servidor de mapas), se muestra un `iframe` de OpenStreetMap y, en último caso, solo el texto de la ubicación.

Después de un `git pull` que cambie `package.json`, hay que correr `npm install` en `frontend/` antes de levantar la aplicación.
