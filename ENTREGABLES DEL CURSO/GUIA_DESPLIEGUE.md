# Guía de Despliegue y Demostración en la Nube / Docker
### Sistema Web Integral para Taller Mecánico — AutoServicios Rápidos S.A.C.
**Curso:** Desarrollo Web Integrado (Semana 17 - 18) | **Universidad Tecnológica del Perú (UTP)**

---

## 📌 1. Logro de Aprendizaje y Objetivo de la Guía

El propósito de esta guía es documentar y evidenciar el cumplimiento del **Criterio 6 de la Rúbrica Final: "Despliegue o demo reproducible"**, implementando una arquitectura distribuida donde:
1. El **Frontend en Angular 19/20** se aloja en un proveedor de hosting estático con CDN global (**Netlify**).
2. El **Backend en Spring Boot 3 (Java 21)** se empaqueta como contenedor Docker y se despliega como Web Service en la nube (**Render**).
3. Se provee una **demo reproducible local** mediante **Docker Compose** para iniciar MySQL, la API REST y la SPA con un solo comando.

---

## 🏛️ 2. Mapa de Arquitectura de Despliegue (Cloud vs Contenedores)

```
========================================================================================
                          ARQUITECTURA CLOUD (NETLIFY + RENDER)
========================================================================================

  [ NAVEGADOR CLIENTE ]
          │
          │ 1. Carga inicial de archivos estáticos (HTML, JS, CSS) vía HTTPS
          ▼
  ┌─────────────────────────────────────────────────────────┐
  │                 NETLIFY (HOSTING ESTÁTICO)              │
  │  - URL: https://taller-mecanico-d5wi.netlify.app    │
  │  - CDN Global de baja latencia                          │
  │  - Reglas de reescritura SPA (_redirects / netlify.toml)│
  │  - Entorno: environment.production.ts                   │
  └───────────────────────────┬─────────────────────────────┘
                              │
                              │ 2. Peticiones RESTful Asíncronas (JSON)
                              │    Preflight OPTIONS + Bearer JWT
                              ▼
  ┌─────────────────────────────────────────────────────────┐
  │              RENDER (PAAS / WEB SERVICE DOCKER)         │
  │  - URL: https://taller-mecanico-evn5.onrender.com        │
  │  - Runtime: Docker Multi-Stage (Maven build + JRE 21)   │
  │  - Detección de puerto dinámico: server.port=${PORT}    │
  │  - CORS Dinámico: APP_CORS_ALLOWED_ORIGINS              │
  │  - Verificación pública de salud: /api/public/ping      │
  │  - Contrato OpenAPI 3 / Swagger: /swagger-ui.html       │
  └───────────────────────────┬─────────────────────────────┘
                              │
                              │ 3. Persistencia Relacional
                              ▼
  ┌─────────────────────────────────────────────────────────┐
  │       BASE DE DATOS H2 EN MEMORIA (DEMO EN RENDER)      │
  │  - Carga automática vía DataInitializer (admin, carlos) │
  │  - En Docker Compose / Local: MySQL 8.0 persistente     │
  └─────────────────────────────────────────────────────────┘
```

---

## 🚀 3. Procedimiento de Despliegue Cloud Paso a Paso (Las 18 Etapas UTP)

Siguiendo la metodología evidencial de las diapositivas oficiales de la UTP:

### Fase A: Preparación y Validación Local (Etapas 01 a 04)
1. **Comprobar compilación de backend:**
   ```powershell
   cd taller-backend
   .\mvnw.cmd clean test
   ```
   *Evidencia:* 13 pruebas automatizadas pasando con éxito (`BUILD SUCCESS`).
2. **Comprobar ping local:** Iniciar Spring Boot y verificar en navegador:
   `http://localhost:8080/api/public/ping` ➔ `{"status":"ok"}`.
3. **Comprobar compilación de frontend:**
   ```powershell
   cd taller-frontend
   npm run build
   ```
   *Evidencia:* Bundle estático generado en `dist/taller-frontend/browser` con 0 errores.

---

### Fase B: Despliegue del Backend en Render con Docker (Etapas 06 a 11)

1. **Estructura del Contenedor (`taller-backend/Dockerfile`):**
   El backend cuenta con un `Dockerfile` multi-etapa que optimiza el peso final de la imagen a menos de 250 MB:
   * **Etapa 1:** Compilación con Maven 3.9 y JDK 21 Temurin.
   * **Etapa 2:** Imagen final ligera con JRE 21 sin herramientas de compilación, ejecutada bajo un usuario no root (`spring:spring`).
2. **Detección de puerto dinámico:**
   Render asigna un puerto variable en la variable de entorno `PORT`. En `application.properties` se configuró:
   ```properties
   server.port=${PORT:8080}
   ```
3. **Pasos en el panel de Render (render.com):**
   * Crear cuenta e iniciar sesión en **Render**.
   * Hacer clic en **New +** ➔ **Web Service**.
   * Conectar el repositorio de GitHub: `https://github.com/diegomejia3435-lang/taller_mecanico`.
   * **Configuración del servicio:**
     * **Name:** `taller-mecanico-api`
     * **Root Directory:** `taller-backend`
     * **Environment:** `Docker`
     * **Region:** Ohio (US East) o Frankfurt
     * **Plan:** Free
   * **Variables de Entorno (Environment Variables):**
     * `SPRING_PROFILES_ACTIVE`: `prod`
     * `PORT`: `8080`
     * `JWT_SECRET`: `clave-produccion-taller-mecanico-2026-segura-utp-render-cloud`
     * `APP_CORS_ALLOWED_ORIGINS`: `https://tu-sitio.netlify.app,http://localhost:4200`
   * Hacer clic en **Deploy Web Service**.
4. **Verificación en Render:**
   Una vez concluido el despliegue, copiar la URL HTTPS pública (ej. `https://taller-mecanico-evn5.onrender.com`) y verificar:
   * `https://taller-mecanico-evn5.onrender.com/api/public/ping` ➔ Retorna `200 OK`.
   * `https://taller-mecanico-evn5.onrender.com/swagger-ui.html` ➔ Muestra la interfaz Swagger interactiva.

---

### Fase C: Despliegue del Frontend en Netlify (Etapas 12 a 15)

1. **Configuración de Producción en Angular:**
   En `src/environments/environment.production.ts`, la variable `apiUrl` apunta a la URL HTTPS de Render:
   ```typescript
   export const environment = {
     production: true,
     apiUrl: 'https://taller-mecanico-evn5.onrender.com'
   };
   ```
   En `angular.json`, la sección `fileReplacements` sustituye automáticamente `environment.ts` durante `npm run build`.
2. **Regla de Redirección SPA (`_redirects` y `netlify.toml`):**
   Para evitar que al recargar páginas como `/clientes` o `/ordenes` Netlify devuelva un error `404 Not Found`, se configuró en `public/_redirects`:
   ```
   /*    /index.html   200
   ```
3. **Pasos en el panel de Netlify (netlify.com):**
   * Iniciar sesión en **Netlify**.
   * Seleccionar **Add new site** ➔ **Import an existing project** ➔ **GitHub**.
   * Seleccionar el repositorio `diegomejia3435-lang/taller_mecanico`.
   * **Build Settings:**
     * **Base directory:** `taller-frontend`
     * **Build command:** `npm run build`
     * **Publish directory:** `dist/taller-frontend/browser`
   * Hacer clic en **Deploy Site**.
4. **Sincronización de CORS (Cierre de integración):**
   Copiar el subdominio asignado por Netlify (ej. `https://taller-mecanico-utp.netlify.app`), ir al panel de Render y actualizar la variable `APP_CORS_ALLOWED_ORIGINS` para incluirla:
   ```
   APP_CORS_ALLOWED_ORIGINS = https://taller-mecanico-utp.netlify.app,http://localhost:4200
   ```

---

## 🐳 4. Demostración Local Reproducible con Docker Compose

Si el docente o evaluador desea comprobar el despliegue de manera 100% reproducible en un equipo local sin configurar JDK, Node.js ni MySQL:

### Ejecución en 1 Solo Paso:
En la raíz del proyecto ejecutar:
```bash
docker compose up --build
```

### Qué sucede internamente:
1. Levanta un contenedor MySQL 8 con base `taller_mecanico` y verifica su salud (`healthcheck`).
2. Compila y arranca el contenedor de Spring Boot conectándose a MySQL a través de la red interna Docker `taller-net`.
3. Compila Angular en producción y lo sirve a través de un servidor Nginx en el puerto `4200`.

### Verificación local:
* **Aplicación Web:** `http://localhost:4200`
* **API REST Backend:** `http://localhost:8080/api/public/ping`
* **Swagger UI:** `http://localhost:8080/swagger-ui.html`

---

## 🛠️ 5. Matriz Práctica de Diagnóstico de Errores Cloud (Metodología UTP)

| Síntoma Observado | Causa Técnica | Primera Evidencia | Dónde Corregir |
| :--- | :--- | :--- | :--- |
| **`Port scan timeout` en Render** | El contenedor escucha en puerto fijo y Render no detecta el servicio. | Render Runtime Logs | `application.properties`: `server.port=${PORT:8080}`. |
| **`404 Not Found` al refrescar ruta SPA** | Netlify busca un archivo físico `/clientes` que no existe en el CDN. | DevTools Network: Document 404 | `public/_redirects`: `/* /index.html 200`. |
| **`status 0` + Bloqueo de CORS** | El backend no tiene el dominio de Netlify en sus orígenes autorizados. | DevTools Network: Preflight `OPTIONS` fallido | Variable `APP_CORS_ALLOWED_ORIGINS` en Render y `SecurityConfig.java`. |
| **`Mixed Content Error`** | La SPA en HTTPS intenta consultar una API en HTTP no seguro. | Consola del navegador: Bloqueo de contenido mixto | `environment.production.ts`: Usar `https://...`. |
| **Respuesta `401 Unauthorized`** | Token JWT no enviado en la cabecera o expirado. | DevTools Network: Request Headers | `authInterceptor` y expiración en `application-prod.properties`. |
| **Demora en primera petición (Render Free)** | Cold start por suspensión de contenedores inactivos en plan gratuito. | Render Logs: "Spinning up instance" | Esperar ~30s al reactivar el servicio. |

---

## 🎤 6. Guion Técnico para la Sustentación en Vivo (Qué decir al docente)

> *"Profesor, para dar cumplimiento al criterio de Despliegue y Demo Reproducible de la rúbrica, implementamos una solución desacoplada en dos plataformas cloud complementarias:*
>
> 1. *En **Netlify** alojamos el frontend Angular como una Single Page Application estática distribuida globalmente sobre CDN, configurando las reglas de reescritura en `_redirects` para garantizar que las rutas internas mantengan navegación fluida sin arrojar error 404 al recargar.*
> 2. *En **Render** desplegamos la API RESTful de Spring Boot utilizando una imagen Docker multi-etapa que optimiza la seguridad ejecutándose bajo un usuario sin privilegios root y adaptándose al puerto dinámico mediante `${PORT}`.*
> 3. *La comunicación entre ambos servicios está blindada mediante HTTPS/TLS de extremo a extremo, políticas de CORS dinámicas y autenticación Stateless con tokens JWT.*
> 4. *Adicionalmente, para garantizar la reproducibilidad académica en cualquier entorno, incluimos un archivo `docker-compose.yml` que permite levantar todo el stack de contenedores (MySQL, Backend y Nginx Frontend) con un solo comando."*
