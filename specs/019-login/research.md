# Research: CU-09 — Iniciar sesión

**Date**: 2026-11-20 | **Plan**: [plan.md](plan.md)

No quedaron `NEEDS CLARIFICATION` en la spec; este archivo documenta las decisiones de diseño que surgen de cruzar la spec con el código existente.

---

## D-01: Mapeo de roles de DB a autoridades de Spring Security

**Decision**: Los valores del CHECK constraint de la tabla (`CLIENT`, `SERVICE_PROVIDER`, `ADMIN`) se mapean a las authority strings que ya espera `WebSecurityConfig` (`CLIENTE`, `PRESTADOR`, `ADMINISTRADOR`).

**Rationale**: `WebSecurityConfig` ya tiene `ROL_CLIENTE = "CLIENTE"`, `ROL_PRESTADOR = "PRESTADOR"` y `ROL_ADMINISTRADOR = "ADMINISTRADOR"` usando `hasAuthority(...)`. Los claims del JWT deben llevar esos strings exactos. No se puede cambiar `WebSecurityConfig`.

**Alternatives considered**:
- Usar los mismos valores en DB y JWT (`CLIENT`, etc.): requeriría cambiar `WebSecurityConfig`, que está en la lista de archivos protegidos.
- Crear un enum DB diferente con los valores de Spring Security: rompe el contrato del CHECK en la spec.

**Where the mapping lives**: método privado en `IniciarSesionHandlerImpl` y método `toAuthority()` en `UserRole` enum.

```
UserRole.CLIENT           → JWT authority "CLIENTE"
UserRole.SERVICE_PROVIDER → JWT authority "PRESTADOR"
UserRole.ADMIN            → JWT authority "ADMINISTRADOR"
```

---

## D-02: Duración del JWT — `jwt.expiration` en `application.yml`

**Decision**: Añadir `jwt.expiration: 18000000` (5 horas en ms, igual al valor actual hardcodeado) como valor por defecto en `application.yml`. El constructor de `JwtProvider` acepta un segundo parámetro `long expiration`. `WebSecurityConfig.jwtProvider()` lo inyecta con `@Value("${jwt.expiration}")`.

**Rationale**: FR-013 de la spec requiere que la duración sea configurable sin cambiar el código. El valor actual (5 h) se convierte en el default de `application.yml`; los entornos que necesiten otro valor lo sobreescriben con una variable de ambiente.

**Alternatives considered**:
- Hacer `JwtProvider` un `@Component` con `@Value` propio: crearía conflicto con el `@Bean` de `WebSecurityConfig` que ya lo instancia.
- Dejar el valor hardcodeado y solo documentarlo: incumple FR-013.

---

## D-03: Contraseña del Administrador via Liquibase

**Decision**: El changeset `004-datos-iniciales-admin.sql` usa la sintaxis `${admin_password_hash}` de sustitución de Liquibase. Spring Boot expone el valor como `spring.liquibase.parameters.admin_password_hash: ${ADMIN_PASSWORD_HASH}` en `application.yml`.

**Rationale**: La contraseña ya debe estar hasheada con BCrypt antes de pasarla (el valor de `ADMIN_PASSWORD_HASH` que se configura en el entorno es un hash BCrypt de la contraseña real, nunca la contraseña en texto plano). Liquibase 4.x reemplaza `${parameter}` en archivos SQL referenciados desde `sqlFile`.

**Alternatives considered**:
- Hash calculado en código Java al arrancar si la tabla está vacía: requeriría lógica de arranque fuera del workflow de Liquibase, mezclando migración con lógica de aplicación.
- XML changeset con `<property>`: más verboso y rompe la consistencia del proyecto (todos los changesets usan `.sql`).

**Setup required by deployer**:
1. Generar hash BCrypt del password elegido (p.ej. con `htpasswd -bnBC 12 "" <password>`)
2. Exportar como env var: `ADMIN_PASSWORD_HASH=<bcrypt-hash>`

---

## D-04: Reset del contador al expirar el bloqueo (decisión #A de la spec)

**Decision**: En `IniciarSesionHandlerImpl`, antes de verificar la contraseña, si `lockedUntil != null && lockedUntil <= now()`, se resetean `failedAttempts = 0` y `lockedUntil = null` y se guarda la entidad. Luego se sigue con la verificación de contraseña normalmente. Un fallo posterior contará como el primer intento de una nueva secuencia.

**Rationale**: Decisión A acordada con el equipo (ver spec.md). El reset ocurre por expiración de tiempo, independientemente de si el siguiente intento es exitoso.

---

## D-05: `correlationId` en el endpoint público `/api/public/auth/login`

**Decision**: `JwtRequestFilter` es un `@Component` que `OncePerRequestFilter` registra para TODAS las requests (incluidas `/api/public/**`). Para requests sin token válido siempre construye una sesión anónima con `UUID.randomUUID()` como `correlationId`. El controlador usa `SessionContextHolder.getSession().correlationId()` para los `ErrorResponse`.

**Rationale**: El filtro corre antes del controlador. Las requests públicas sin JWT siempre tienen una sesión anónima disponible con un correlationId fresco. No hay que generar UUID manualmente en el controlador.

---

## D-06: Almacenamiento del JWT en el frontend

**Decision**: El token JWT se guarda en `localStorage` bajo la clave `chambapp_session`. `SessionProvider` inicializa el contexto desde `localStorage` al montar, y lo limpia cuando el token expira o el usuario cierra sesión.

**Rationale**: Sin persistencia en `localStorage`, al recargar la página el usuario pierde la sesión aunque el JWT siga siendo válido. `sessionStorage` pierde la sesión al cerrar la pestaña, que es demasiado restrictivo para el flujo de trabajo.

**Alternatives considered**:
- Solo en Context (sin localStorage): la sesión se pierde en cada recarga de página.
- Cookies HttpOnly: más seguras contra XSS, pero requieren coordinación con el backend para configurarlas (fuera del alcance de este caso de uso).

**Security note**: El token en `localStorage` es accesible por JS de la misma origin. Riesgo aceptable para este alcance; se puede migrar a cookies en el futuro.

---

## D-07: Interceptor Axios para 401

**Decision**: `http.service.ts` agrega un interceptor de respuesta que, ante un `401`, limpia `localStorage`, invoca `SessionProvider.logout()` y redirige a `/login` usando `window.location.href` (no `useNavigate`, ya que el interceptor está fuera del árbol React).

**Rationale**: El lineamiento de frontend sección 5 indica que un interceptor de respuesta atiende el 401 y cierra la sesión. `window.location.href` es el mecanismo correcto desde fuera de un componente React.

---

## D-08: `updated_at` — gestión en JPA, no en DB

**Decision**: `UserAccountEntity` usa `@PrePersist` y `@PreUpdate` para gestionar `created_at` y `updated_at`. No se crea un trigger en PostgreSQL.

**Rationale**: El proyecto no tiene triggers en ninguna tabla existente. JPA lifecycle callbacks son consistentes con el enfoque simple-first del proyecto.
