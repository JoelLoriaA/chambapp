# ChambApp

Plataforma móvil de intermediación bajo demanda para servicios
informales en Costa Rica: limpieza de tanques sépticos, fletes con
cajón y reparaciones de urgencia.

**Universidad de Costa Rica · Sede del Atlántico · Recinto de Paraíso**  
**Curso:** IF-6100, Análisis y Diseño de Software  
**Profesor:** MSc. Leonardo Camacho Navarro  
**Ciclo:** II Ciclo 2026  
**Grupo:** 2

## Integrantes

| Nombre | Carné |
|--------|-------|
| Joel Loría Arcia | [carné omitido] |
| Jorge Paolo Arellano Maroto | [carné omitido] |
| Emanuel Bolívar Araya Sanabria | [carné omitido] |

## Documentación

Toda la documentación del proyecto está en [`docs/`](docs/README.md).

## Cómo levantar el proyecto

La guía completa, con los requisitos, los problemas frecuentes y cómo verificar
cada parte, está en
[docs/06-configuracion/ambiente-de-desarrollo.md](docs/06-configuracion/ambiente-de-desarrollo.md).
En resumen:

| Parte | Tecnología | Cómo se levanta |
|-------|------------|-----------------|
| Base de datos | PostgreSQL 16 con migraciones de Liquibase | `docker compose up -d` desde la raíz |
| Backend | Spring Boot 4.1, Java 26 y Gradle | `./gradlew bootRun` desde `backend/` |
| Frontend | React 19, TypeScript y Vite | `npm run dev` desde `frontend/` |

1. Copie `.env.example` como `.env` y complete `DB_PASSWORD` y `JWT_SECRET`
   (paso 2 de la guía).
2. Levante la base de datos con Docker o con PostgreSQL instalado localmente
   (paso 3).
3. Levante el backend y abra
   [http://localhost:8080/api/public/health](http://localhost:8080/api/public/health):
   debe responder `"status": "OK"` con tres categorías activas.
