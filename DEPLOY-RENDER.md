# Guia de Despliegue en Render.com (GRATIS)

## Por que Render.com

- Tier gratuito sin tarjeta de credito
- Soporta Docker (Spring Boot)
- Base de datos PostgreSQL gratis
- Deploy desde GitHub automatico
- URL publica HTTPS incluida

> **Nota:** SQL Server no esta disponible gratis en ningun hosting. Render ofrece 
> PostgreSQL gratis y gracias a que usamos Clean Architecture con JPA/Hibernate, 
> el cambio de base de datos solo requiere cambiar el profile de Spring 
> (application-render.properties). El codigo Java no cambia ni una linea.

---

## Paso 1: Subir el proyecto a GitHub

1. Crear un repositorio nuevo en github.com (puede ser privado)
2. En tu terminal:

```bash
cd chn-prestamos
git init
git add .
git commit -m "CHN Prestamos - Sistema completo"
git branch -M main
git remote add origin https://github.com/TU_USUARIO/chn-prestamos.git
git push -u origin main
```

---

## Paso 2: Crear cuenta en Render.com

1. Ir a https://render.com
2. Click en "Get Started for Free"
3. Registrarse con tu cuenta de GitHub (recomendado, asi conecta los repos)

---

## Paso 3: Crear la Base de Datos PostgreSQL

1. En el Dashboard de Render, click en **"New +"** > **"PostgreSQL"**
2. Configurar:
   - **Name:** `chn-prestamos-db`
   - **Database:** `chn_prestamos`
   - **User:** `chn_admin`
   - **Region:** Oregon (US West) o el mas cercano
   - **Plan:** **Free**
3. Click en **"Create Database"**
4. Esperar a que se cree (1-2 minutos)
5. Una vez creada, ir a la seccion **"Info"** y copiar:
   - **Internal Database URL** (la que empieza con `postgres://...`)
   - Se ve algo como: `postgres://chn_admin:XXXX@dpg-XXXX.oregon-postgres.render.com/chn_prestamos`

**IMPORTANTE:** Guarda esa URL, la necesitas en el paso siguiente.

---

## Paso 4: Preparar el Backend para Render

Antes de subir a GitHub, renombra el Dockerfile para Render:

```bash
cd backend
cp Dockerfile Dockerfile.sqlserver    # Guardar el original
cp Dockerfile.render Dockerfile       # Usar el de Render
git add .
git commit -m "Configurar para deploy en Render con PostgreSQL"
git push
```

El Dockerfile.render ya tiene `SPRING_PROFILES_ACTIVE=render` que hace que
Spring Boot use `application-render.properties` (PostgreSQL) en lugar del
default (SQL Server).

---

## Paso 5: Desplegar el Backend en Render

1. En Render Dashboard, click en **"New +"** > **"Web Service"**
2. Seleccionar **"Build and deploy from a Git repository"** > Next
3. Conectar tu repositorio `chn-prestamos`
4. Configurar:
   - **Name:** `chn-prestamos-api`
   - **Region:** Mismo que la base de datos
   - **Branch:** `main`
   - **Root Directory:** `backend`
   - **Runtime:** **Docker**
   - **Plan:** **Free**
5. En la seccion **"Environment Variables"**, agregar:

| Variable        | Valor                                                    |
|-----------------|----------------------------------------------------------|
| `DATABASE_URL`  | (pegar la Internal Database URL del paso 3)              |
| `DB_USER`       | `chn_admin`                                              |
| `DB_PASSWORD`   | (la password que Render genero para tu DB)               |
| `JWT_SECRET`    | `chnPrestamosBancarios2024SecretKeyMustBeAtLeast256Bits` |
| `PORT`          | `8080`                                                   |

6. Click en **"Create Web Service"**
7. Esperar el build (5-10 minutos la primera vez)
8. Cuando diga **"Live"**, tu API esta en: `https://chn-prestamos-api.onrender.com`

**Verificar:** Abrir `https://chn-prestamos-api.onrender.com/api/auth/login` 
en el navegador. Deberia devolver un error 405 (Method Not Allowed) que 
confirma que la API esta corriendo.

---

## Paso 6: Desplegar el Frontend en Render

1. Primero, actualizar la URL del API en el frontend.
   Editar `frontend/src/api.js`:

```javascript
// Cambiar esta linea:
const API_BASE = '/api';

// Por esta (con tu URL real del backend):
const API_BASE = 'https://chn-prestamos-api.onrender.com/api';
```

2. Commit y push:
```bash
git add .
git commit -m "Configurar URL de API para produccion"
git push
```

3. En Render Dashboard, click en **"New +"** > **"Static Site"**
4. Configurar:
   - **Name:** `chn-prestamos-web`
   - **Branch:** `main`
   - **Root Directory:** `frontend`
   - **Build Command:** `npm install && npm run build`
   - **Publish Directory:** `dist`
5. Click en **"Create Static Site"**
6. Esperar el build (2-3 minutos)
7. Tu frontend estara en: `https://chn-prestamos-web.onrender.com`

---

## Paso 7: Configurar CORS en el Backend

Para que el frontend pueda comunicarse con el backend, agrega la URL del 
frontend a la configuracion CORS.

Editar `backend/src/main/java/.../infrastructure/config/SecurityConfig.java`:

```java
configuration.setAllowedOrigins(List.of(
    "http://localhost:5173",
    "http://localhost:3000",
    "https://chn-prestamos-web.onrender.com"  // <-- Agregar esta linea
));
```

Commit y push. Render redesplegara automaticamente.

---

## Paso 8: Probar

1. Abrir `https://chn-prestamos-web.onrender.com`
2. Login con: `admin@chn.com.gt` / `Admin123!`
3. Crear clientes, solicitudes, aprobar prestamos, registrar pagos

---

## Notas del Tier Gratuito de Render

- El servicio web **se duerme** despues de 15 minutos sin trafico
- La primera peticion despues de dormir tarda ~30 segundos (cold start)
- La base de datos PostgreSQL gratuita **expira en 90 dias**
- Para un demo o presentacion es perfecto
- Si necesitas que no se duerma, el plan Starter es $7/mes

---

## Resumen de URLs finales

| Servicio    | URL                                           |
|-------------|-----------------------------------------------|
| Frontend    | `https://chn-prestamos-web.onrender.com`      |
| Backend API | `https://chn-prestamos-api.onrender.com/api`  |
| PostgreSQL  | Internal URL (solo accesible desde Render)     |

---

## Alternativa: Mantener SQL Server con Docker local

Si solo necesitas mostrar el sistema en tu computadora (presentacion 
presencial), no necesitas hosting. Simplemente:

```bash
docker-compose up --build
```

Y abrir http://localhost:3000. Esto usa SQL Server como pide el examen.
