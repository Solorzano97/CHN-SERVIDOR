# CHN - Sistema de Gestion de Prestamos Bancarios

Sistema web para gestion de prestamos bancarios desarrollado para el Credito Hipotecario Nacional de Guatemala.

## Arquitectura

El sistema implementa **Clean Architecture** con un enfoque de **Modular Monolith**, separando claramente las responsabilidades en tres capas:

```
backend/src/main/java/gt/com/chn/prestamos/
├── domain/              # Capa de Dominio (reglas de negocio puras)
│   ├── model/           # Records inmutables (Cliente, Prestamo, Pago, etc.)
│   ├── repository/      # Interfaces de repositorio (contratos)
│   ├── service/         # Logica de negocio pura (CalculadoraPrestamo)
│   └── exception/       # Excepciones de dominio
├── application/         # Capa de Aplicacion (casos de uso)
│   ├── dto/             # Data Transfer Objects (request/response)
│   └── usecase/         # Orquestadores de logica de negocio
└── infrastructure/      # Capa de Infraestructura
    ├── config/          # Configuracion (Security, DataSeeder)
    ├── controller/      # REST Controllers
    ├── persistence/     # JPA Entities, Adapters, Spring Data Repos
    └── security/        # JWT Token Provider, Auth Filter
```

### Principios y Patrones Aplicados

- **SOLID**: Single Responsibility en cada capa, Open/Closed via interfaces, Dependency Inversion con repository pattern
- **Repository Pattern**: Interfaces de dominio implementadas por adaptadores JPA en infraestructura
- **Factory**: Creacion de prestamos desde solicitudes aprobadas (encapsulada en `GestionSolicitudesUseCase`)
- **Dependency Injection**: Spring IoC para desacoplar implementaciones de base de datos del motor de negocio
- **Inmutabilidad**: Modelos de dominio como Java Records
- **Self-documenting Code**: Variables y funciones con nombres semanticos en espanol

## Stack Tecnologico

| Capa | Tecnologia |
|------|------------|
| Frontend | React 18 + Vite + Tailwind CSS + React Router |
| Backend | Spring Boot 3.2 + Java 17 |
| Persistencia | JPA (Hibernate) + Spring Data |
| Base de Datos | Microsoft SQL Server 2022 |
| Autenticacion | JWT (jjwt) |
| Contenedores | Docker + Docker Compose |

## Esquema de Base de Datos

El esquema sigue normalizacion **3NF** con desnormalizacion justificada:

- **`clientes`**: Datos personales de clientes
- **`solicitudes_prestamo`**: Solicitudes con estado (EN_PROCESO, APROBADO, RECHAZADO)
- **`prestamos`**: Prestamos activos con saldo (desnormalizado `saldo_pendiente` y `total_pagado` por rendimiento en consultas frecuentes)
- **`pagos`**: Historial de pagos en efectivo
- **`usuarios`**: Usuarios del sistema con roles

La desnormalizacion de `saldo_pendiente` y `total_pagado` en la tabla `prestamos` se justifica porque estas columnas son consultadas en cada vista de estado de cuenta, y recalcularlas con SUM() sobre la tabla de pagos impactaria el rendimiento en operaciones cotidianas. La consistencia se garantiza mediante transacciones ACID al registrar cada pago.

Ver el diagrama ER completo en `docs/er-diagram.mermaid`.

## Despliegue con Docker Compose

### Prerrequisitos

- Docker Desktop >= 4.0
- Docker Compose >= 2.0

### Ejecucion

```bash
git clone <url-del-repositorio>
cd chn-prestamos

docker-compose up --build
```

La aplicacion estara disponible en:

| Servicio | URL |
|----------|-----|
| Frontend | http://localhost:3000 |
| Backend API | http://localhost:8080/api |
| SQL Server | localhost:1433 |

### Credenciales por Defecto

| Campo | Valor |
|-------|-------|
| Correo | admin@chn.com.gt |
| Contrasena | Admin123! |
| Rol | ADMIN |

## API Endpoints

### Autenticacion
```
POST /api/auth/login          - Iniciar sesion
POST /api/auth/register       - Registrar usuario
```

### Clientes
```
GET    /api/clientes           - Listar clientes
GET    /api/clientes/{id}      - Obtener cliente
POST   /api/clientes           - Crear cliente
PUT    /api/clientes/{id}      - Actualizar cliente
DELETE /api/clientes/{id}      - Eliminar cliente (cascade solicitudes)
```

### Solicitudes de Prestamo
```
GET  /api/solicitudes              - Listar todas
GET  /api/solicitudes/cliente/{id} - Listar por cliente
GET  /api/solicitudes/{id}         - Obtener solicitud
POST /api/solicitudes              - Crear solicitud
PUT  /api/solicitudes/{id}/resolver - Aprobar o rechazar
```

### Prestamos y Pagos
```
GET  /api/prestamos              - Listar prestamos
GET  /api/prestamos/cliente/{id} - Listar por cliente
GET  /api/prestamos/{id}         - Obtener prestamo con pagos
POST /api/prestamos/pagos        - Registrar pago en efectivo
```

## Seguridad

La autenticacion implementa un flujo basado en JWT (JSON Web Tokens):

1. El usuario se autentica via `/api/auth/login` con correo y contrasena
2. El servidor valida credenciales con BCrypt y emite un JWT firmado con HMAC-SHA256
3. El JWT contiene: `userId`, `email`, `role`, con expiracion de 24 horas
4. El cliente almacena el token y lo envia en el header `Authorization: Bearer <token>`
5. El `JwtAuthenticationFilter` valida cada request autenticado

## Calculo de Cuota Mensual

Se utiliza la formula de amortizacion francesa:

```
M = P * [r(1+r)^n] / [(1+r)^n - 1]
```

Donde:
- M = Cuota mensual
- P = Monto del prestamo
- r = Tasa de interes mensual (anual / 12)
- n = Plazo en meses

## Desarrollo Local (sin Docker)

### Backend
```bash
cd backend
mvn spring-boot:run
```
Requiere Java 17+ y un SQL Server accesible.

### Frontend
```bash
cd frontend
npm install
npm run dev
```
Acceder a http://localhost:5173. El proxy de Vite redirige `/api` al backend.
