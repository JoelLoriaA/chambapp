# Decisiones de diseño

Registro de las decisiones de diseño tomadas al construir el sistema que se apartan de una regla general o que no estaban escritas en los lineamientos. Cada decisión indica su justificación y el caso de uso que la originó.

| Decisión | Justificación | CU |
|----------|---------------|----|
| `GET /api/public/provinces` es una ruta pública, excepción a la regla de que las rutas bajo `/api/public/` solo existen para el inicio de sesión y el registro. | CU-02 reutiliza el catálogo de ubicaciones en el registro del Prestador de Servicio, antes de que exista una sesión. Solo expone datos de referencia no sensibles (provincias y cantones de Costa Rica), sin información de ninguna cuenta. | CU-01 |
