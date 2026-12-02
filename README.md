# Sistema Web Integral para Gestión Operativa y Control de Órdenes de Servicio
### Taller Mecánico AutoServicios Rápidos S.A.C.

![Angular](https://img.shields.io/badge/Angular-19%20%7C%2020-DD0031?style=for-the-badge&logo=angular&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Netlify](https://img.shields.io/badge/Netlify-Frontend_SPA-00C7B7?style=for-the-badge&logo=netlify&logoColor=white)
![Render](https://img.shields.io/badge/Render-Backend_API-46E3B7?style=for-the-badge&logo=render&logoColor=black)
![JWT](https://img.shields.io/badge/JWT-Stateless-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)
![UTP](https://img.shields.io/badge/UTP-Desarrollo_Web_Integrado-C8102E?style=for-the-badge)

---

## 🌐 Despliegue en Vivo (URLs Públicas HTTPS)

La aplicación se encuentra publicada y operativa en la nube mediante una arquitectura desacoplada (**Netlify + Render Docker**):

| Componente | Plataforma | URL Pública HTTPS | Estado |
| :--- | :--- | :--- | :---: |
| **Frontend (Angular SPA)** | Netlify (CDN) | [https://taller-mecanico-d5wi.netlify.app](https://taller-mecanico-d5wi.netlify.app) | Activo |
| **Backend (API REST)** | Render (Docker) | [https://taller-mecanico-evn5.onrender.com](https://taller-mecanico-evn5.onrender.com) | Activo |
| **Health Check (Ping)** | Render | [https://taller-mecanico-evn5.onrender.com/api/public/ping](https://taller-mecanico-evn5.onrender.com/api/public/ping) | `200 OK` |
| **Swagger UI (OpenAPI 3)** | Render | [https://taller-mecanico-evn5.onrender.com/swagger-ui.html](https://taller-mecanico-evn5.onrender.com/swagger-ui.html) | Activo |

> **Nota sobre el entorno demo en la nube:** El backend desplegado en el plan gratuito de Render ejecuta el perfil `prod` con base de datos **H2 en memoria** (`DataInitializer` precarga usuarios y registros de prueba en cada arranque). Si el contenedor entra en reposo por inactividad (~15 min), la primera petición puede demorar unos segundos en reactivarlo (*cold start*). Para detalles completos del despliegue y diagnóstico de incidentes, consultar [`ENTREGABLES DEL CURSO/GUIA_DESPLIEGUE.md`](./ENTREGABLES%20DEL%20CURSO/GUIA_DESPLIEGUE.md).

---

## 📌 1. Descripción del Proyecto

El presente proyecto es una solución web empresarial integral desarrollada para el taller automotriz **AutoServicios Rápidos S.A.C.** (Arequipa). El sistema reemplaza los antiguos registros físicos en papel por una plataforma digital distribuida en tres capas, permitiendo centralizar la gestión de clientes, agilizar el diagnóstico técnico vehicular por placa y controlar el ciclo de vida de las órdenes de trabajo con cotizaciones estandarizadas y trazabilidad de mecánicos.

---

## 🏛️ 2. Arquitectura del Sistema (3 Capas Reales)

El proyecto implementa un desacoplamiento físico y lógico total entre cliente, servidor y datos:

```
┌────────────────────────────────────────────────────────────────────────┐
│                        CAPA CLIENTE (FRONTEND SPA)                     │
│  Angular 19/20 Standalone · TypeScript · SCSS · Angular Signals        │
│  - ReactiveFormsModule (Validaciones síncronas por Regex)              │
│  - Router con Lazy Loading (loadComponent) y Route Guards              │
│  - HttpClient + authInterceptor (Bearer Token) & errorInterceptor     │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │ Peticiones HTTP Asíncronas
                                    │ RESTful JSON (Port 8080)
┌───────────────────────────────────▼────────────────────────────────────┐
│                        CAPA SERVIDOR (BACKEND REST)                    │
│  Spring Boot 3 (Java 21) · Spring Security 6 · Spring Data JPA        │
│  - Autenticación Stateless basada en tokens JWT (HMAC-SHA256)          │
│  - Filtros JwtAuthFilter y SqlInjectionFilter                          │
│  - Arquitectura en capas: Controllers, Services, Repositories, DTOs    │
│  - GlobalExceptionHandler (RFC 9457 ProblemDetail para 4xx y 5xx)      │
│  - Swagger UI & OpenAPI 3 (/swagger-ui.html)                           │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │ Persistencia Transaccional
                                    │ JDBC / Hibernate ORM (Port 3306)
┌───────────────────────────────────▼────────────────────────────────────┐
│                    CAPA TRANSACCIONAL (BASE DE DATOS)                  │
│  MySQL 8.0 (InnoDB) · Claves foráneas · Restricciones UNIQUE           │
│  Tablas: usuarios, roles, clientes, vehiculos, ordenes, detalles, etc. │
└────────────────────────────────────────────────────────────────────────┘
```

---

## 🚀 3. Ejecución Reproducible (Docker Compose) y Puesta en Marcha Local

### Opción A: Demo Reproducible en 1 Comando (Docker Compose)
Permite levantar **MySQL 8.0 + Backend Spring Boot + Frontend Angular (Nginx)** sin instalar Java, Node ni MySQL en el equipo:

```bash
docker compose up --build
```
* **Frontend Angular (Nginx):** `http://localhost:4200`
* **Backend API REST:** `http://localhost:8080/api/public/ping`
* **Swagger UI:** `http://localhost:8080/swagger-ui.html`

---

### Opción B: Ejecución Manual en Entorno Local

#### Prerrequisitos
* **Java Development Kit (JDK):** Versión 21 (o 17+).
* **Node.js:** Versión 18+ (recomendado 20 LTS o superior) y **npm**.
* **Motor de Base de Datos:** Servidor **MySQL 8.0** activo en el puerto local `3306`.
* **Git:** Para clonar el repositorio.

---

### Paso 1: Configurar la Base de Datos MySQL

1. Iniciar el servicio local de MySQL:
   ```powershell
   net start MySQL80
   ```
2. La base de datos `taller_mecanico` se crea automáticamente gracias al parámetro `createDatabaseIfNotExist=true` en la cadena de conexión.
3. Si tu contraseña de root en MySQL difiere de `123456`, puedes definir la variable de entorno `DB_PASSWORD` (por ejemplo `$env:DB_PASSWORD="1234"`) o editar `taller-backend/src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/taller_mecanico?createDatabaseIfNotExist=true}
   spring.datasource.username=${DB_USERNAME:root}
   spring.datasource.password=${DB_PASSWORD:123456}
   ```

---

### Paso 2: Ejecutar el Backend (Spring Boot)

1. Abrir una terminal en la carpeta `taller-backend`:
   ```powershell
   cd taller-backend
   ```
2. Iniciar la aplicación con el Maven Wrapper incluido:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   *(En Linux/macOS: `./mvnw spring-boot:run`)*
3. **Verificación:** Al iniciar verás el mensaje:
   `Tomcat started on port 8080 (http)`
4. **Verificación de Contrato REST (Swagger UI):**
   Abre tu navegador en: 👉 **`http://localhost:8080/swagger-ui.html`**  
   Y comprueba el ping de conectividad: 👉 **`http://localhost:8080/api/public/ping`**

---

### Paso 3: Ejecutar el Frontend (Angular)

1. Abrir otra terminal en la carpeta `taller-frontend`:
   ```powershell
   cd taller-frontend
   ```
2. Instalar dependencias si es la primera ejecución:
   ```powershell
   npm install
   ```
3. Iniciar el servidor de desarrollo de Angular:
   ```powershell
   npm start
   # o: npx ng serve
   ```
4. **Acceder a la aplicación:** Abre tu navegador en 👉 **`http://localhost:4200`**

---

## 🔑 4. Roles y Credenciales de Demostración

| Rol | Usuario | Contraseña | Permisos y Alcance en el Sistema |
| :--- | :--- | :--- | :--- |
| **ADMIN** | `admin` | `1234` | Acceso irrestricto: Gestión de usuarios, clientes, vehículos, mecánicos, emisión/eliminación de órdenes y reportes. |
| **MECANICO** | `carlos` | `1234` | Gestión técnica: Consulta de vehículos por placa, actualización de estado en órdenes asignadas y cotización de servicios. |
| **CLIENTE** | `77777777` | `1234` | Consulta de solo lectura: Historial técnico de mantenimientos de sus vehículos registrados. |

---

## 📡 5. Matriz de Endpoints de la API REST

| Método | Endpoint | Descripción | Rol Requerido |
| :---: | :--- | :--- | :---: |
| `GET` | `/api/public/ping` | Verificación de disponibilidad de la API REST | Público (Sin token) |
| `POST` | `/api/auth/login` | Autenticación y entrega de token JWT firmado | Público (Sin token) |
| `GET` | `/v3/api-docs` | Especificación JSON de OpenAPI 3 | Público |
| `GET` | `/swagger-ui.html` | Interfaz interactiva de pruebas Swagger UI | Público |
| `GET` | `/api/clientes` | Listado general de clientes registrados | `ADMIN` |
| `POST` | `/api/clientes` | Registro de nuevo cliente con validaciones | `ADMIN` |
| `GET` | `/api/clientes/{id}` | Consulta detallada de cliente por ID | `ADMIN` |
| `PUT` | `/api/clientes/{id}` | Actualización completa de datos de cliente | `ADMIN` |
| `DELETE` | `/api/clientes/{id}` | Eliminación física o baja lógica de cliente | `ADMIN` |
| `GET` | `/api/vehiculos` | Listado general de vehículos en taller | `ADMIN`, `MECANICO` |
| `POST` | `/api/vehiculos` | Alta de nuevo vehículo con asignación a cliente | `ADMIN` |
| `GET` | `/api/vehiculos/buscar?placa=...` | Búsqueda rápida de historial técnico por placa | `ADMIN`, `MECANICO` |
| `PUT` | `/api/vehiculos/{id}` | Edición de kilometraje, marca y modelo | `ADMIN` |
| `DELETE` | `/api/vehiculos/{id}` | Eliminación de vehículo sin órdenes activas | `ADMIN` |
| `GET` | `/api/ordenes` | Listado de órdenes de trabajo activas | `ADMIN`, `MECANICO` |
| `POST` | `/api/ordenes` | Emisión de orden con mecánico y servicios | `ADMIN` |
| `PUT` | `/api/ordenes/{id}` | Transición de estado (`PENDIENTE`, `EN_PROCESO`, `FINALIZADO`) | `ADMIN`, `MECANICO` |
| `DELETE` | `/api/ordenes/{id}` | Anulación de orden de servicio | `ADMIN` |
| `GET` | `/api/usuarios` | Gestión de cuentas de usuario y asignación de roles | `ADMIN` |

---

## 🧪 6. Pruebas Automatizadas y Colección Postman

### Ejecución de Pruebas Unitarias y de Integración (Backend)
El backend incluye una suite de **13 pruebas automatizadas** que validan controladores WebMvc, servicios de negocio, unicidad de repositorios y transaccionalidad con rollback:
```powershell
cd taller-backend
.\mvnw.cmd test
```
*Resultado esperado:* **`Tests run: 13, Failures: 0, Errors: 0, Skipped: 0` (BUILD SUCCESS)**.

### Colección Postman con Runner Automatizado
En la raíz del proyecto se encuentra la carpeta [`/postman`](./postman):
1. Importar en Postman:
   - `TallerMecanico_API.postman_collection.json`
   - `TallerMecanico_Local.postman_environment.json`
2. Seleccionar el entorno **`Taller Mecánico - Entorno Local`**.
3. Correr la colección con el **Collection Runner** para verificar automáticamente la captura del token JWT, permisos por rol (`401`, `403`), CRUDs (`201`, `204`) y consultas JPQL.

---

## 🎯 7. Decisiones Técnicas Justificadas

* **Arquitectura Standalone en Angular:** Se descartó el uso de `NgModule` tradicional en favor de la arquitectura moderna introducida en Angular 17/19/20, lo que reduce el acoplamiento, permite carga perezosa de rutas a nivel de componente (`loadComponent`) y genera bundles más ligeros.
* **Angular Signals:** Se incorporaron Signals (`signal()`, `computed()`) para gestionar el estado síncrono y reactivo de los componentes, evitando fugas de memoria por suscripciones manuales de Observables en la interfaz.
* **Seguridad Stateless mediante JWT:** El servidor no mantiene estado de sesión (`SessionCreationPolicy.STATELESS`), lo que garantiza escalabilidad horizontal. El token se firma con algoritmo HMAC-SHA256 y viaja protegido bajo el estándar `Authorization: Bearer <token>`.
* **Almacenamiento en `sessionStorage`:** A diferencia de `localStorage`, `sessionStorage` destruye las credenciales al cerrar la pestaña o ventana del navegador, reduciendo el riesgo de secuestro de sesión en terminales operativas del taller.
* **Interceptores HTTP Funcionales:** Uso de `HttpInterceptorFn` (`authInterceptor` y `errorInterceptor`) registrados en `app.config.ts`, permitiendo la inyección automática de cabeceras y la captura centralizada de errores HTTP sin duplicar lógica en cada servicio.
* **Formato de Errores RFC 9457 (`ProblemDetail`):** El `GlobalExceptionHandler` de Spring Boot formatea las excepciones de negocio y de validación en JSON semánticos estándar con código de estado, timestamp, mensaje amigable y ruta afectada, impidiendo la exposición de *stack traces*.
* **Prevención de Doble Clic (Idempotencia):** Todos los formularios reactivos cuentan con un signal de estado `enviando` que deshabilita inmediatamente el botón de envío y cambia su texto durante el vuelo de la petición asíncrona, impidiendo inserciones duplicadas concurrentes.
* **Despliegue Cloud Desacoplado (Netlify + Render Docker) y Reproducibilidad:** El frontend estático compilado se publica en CDN global con reescritura SPA (`public/_redirects` y `netlify.toml` para evitar 404 en recargas), mientras que el backend se empaqueta en un `Dockerfile` multi-etapa con JRE 21 y usuario no-root (`spring:spring`), puerto dinámico `${PORT}` y CORS configurable por variables de entorno (`APP_CORS_ALLOWED_ORIGINS`). Para la demo cloud se emplea H2 en memoria (parametrizable a MySQL/PostgreSQL vía `DB_URL` y `DB_DRIVER` sin cambiar código), y se incluye `docker-compose.yml` para despliegue local reproducible con MySQL 8.

---

## 👥 8. Integrantes del Equipo (Desarrollo Web Integrado)

| Nombre Completo | Usuario GitHub | Rol / Aportes Principales |
| :--- | :--- | :--- |
| **Diego Alonso Mejia Huisacayna** | [`diegomejia3435-lang`](https://github.com/diegomejia3435-lang) | Líder de Proyecto / Integración Full-Stack |
| **Abrahan Emanuel Yucra Illanes** | [`yucraabrahan32-blip`](https://github.com/yucraabrahan32-blip) | Frontend Angular 19/20 & Seguridad JWT |
| **Christian Jesus Chambi Quispe** | [`Chris-676`](https://github.com/Chris-676) | Backend Spring Boot 3 & Persistencia MySQL |

---

## 📂 9. Estructura del Repositorio (Árbol de Archivos)

```text
taller_mecanico/
├── README.md                                                    # Documentación principal del proyecto
├── docker-compose.yml                                           # Orquestación local reproducible (MySQL + Backend + Frontend)
├── netlify.toml                                                 # Configuración de build y redirecciones SPA para Netlify
│
├── ENTREGABLES DEL CURSO/                                       # Documentación consolidada de avances y sustentación
│   ├── WEB PC1.pptx                                             # Presentación Avance 1 (PC1)
│   ├── Infome taller_mecanico.pdf                               # Informe inicial del proyecto (Avance 1)
│   ├── Avance 2.pdf                                             # Entregable Avance 2 (API REST y Seguridad)
│   ├── Informe taller_mecanico - APF3.docx                      # Informe formal Avance 3 (Angular + Integración)
│   ├── GrupoX_ResumenEjecutivo_Rev3.pdf                         # Resumen Ejecutivo oficial (Revisión 3)
│   ├── Sustentacion_APF3_Taller_Mecanico_UTP.pptx               # Presentación final institucional (UTP)
│   ├── Guia_Evidencia_End_to_End_Sustentacion.docx              # Guion de evidencia End-to-End en 3 capas
│   ├── GUIA_DESPLIEGUE.md                                       # Guía paso a paso de despliegue Cloud (Render + Netlify)
│   ├── Guia_Defensa_Final_Rubrica_Semana18.docx                 # Guía de defensa técnica — Rúbrica Semana 18
│   └── Checklist Proyecto Integrador - Desarrollo Web Integrado.pdf
│
├── postman/                                                     # Colección y entorno oficial para pruebas de la API REST
│   ├── README.md                                                # Instrucciones de importación y Collection Runner
│   ├── TallerMecanico_API.postman_collection.json               # 17 peticiones con pruebas automatizadas (JWT, CRUD, CORS)
│   └── TallerMecanico_Local.postman_environment.json            # Variables de entorno (baseUrl, tokens e IDs)
│
├── taller-backend/                                              # API RESTful en Spring Boot 3 (Java 21)
│   ├── Dockerfile                                               # Build multi-etapa (Maven + JRE 21 no-root) para Render/Docker
│   ├── .dockerignore
│   ├── pom.xml                                                  # Dependencias (Web, JPA, Security, JWT, MySQL, H2, PDF/Excel)
│   ├── mvnw / mvnw.cmd                                          # Maven Wrapper
│   └── src/
│       ├── main/
│       │   ├── java/com/taller/
│       │   │   ├── TallerApplication.java                       # Punto de entrada Spring Boot
│       │   │   ├── config/                                      # SecurityConfig (JWT + CORS dinámico) y GlobalExceptionHandler
│       │   │   ├── controller/
│       │   │   │   ├── api/                                     # Controladores REST (Auth, Clientes, Vehículos, Órdenes, Usuarios, Ping, Swagger)
│       │   │   │   └── ...                                      # Controladores web y exportación de reportes
│       │   │   ├── dto/                                         # LoginRequest, AuthResponse y objetos de transferencia
│       │   │   ├── entity/                                      # Cliente, Vehiculo, OrdenMantenimiento, Servicio, Usuario, Rol
│       │   │   ├── exception/                                   # Excepciones de negocio (404 / 409)
│       │   │   ├── reports/                                     # Exportadores PDF (OpenPDF) y Excel (Apache POI)
│       │   │   ├── repository/                                  # Repositorios Spring Data JPA + consultas JPQL
│       │   │   ├── security/                                    # JwtService, JwtAuthFilter, CustomUserDetailsService, SqlInjectionFilter
│       │   │   └── service/                                     # Lógica de negocio transaccional + DataInitializer
│       │   └── resources/
│       │       ├── application.properties                       # Perfil local por defecto (MySQL + puerto dinámico ${PORT})
│       │       ├── application-prod.properties                  # Perfil cloud Render (H2 en memoria + CORS/JWT por env vars)
│       │       └── templates/                                   # Vistas Thymeleaf
│       └── test/
│           ├── java/com/taller/                                 # 13 pruebas unitarias, integración WebMvc y rollback transaccional
│           └── resources/application.properties                 # Configuración H2 aislada para pruebas (mvnw test)
│
└── taller-frontend/                                             # Aplicación SPA en Angular 19/20 (Standalone + Signals)
    ├── Dockerfile                                               # Build multi-etapa (Node 20 + Nginx Alpine)
    ├── .dockerignore
    ├── nginx.conf                                               # Servidor Nginx con fallback SPA y proxy /api
    ├── netlify.toml                                             # Configuración local de Netlify
    ├── angular.json                                             # fileReplacements para producción y configuración de build
    ├── package.json
    ├── public/
    │   └── _redirects                                           # Regla /* /index.html 200 (evita 404 al recargar rutas SPA)
    └── src/
        ├── environments/
        │   ├── environment.ts                                   # Entorno local (http://localhost:8080)
        │   └── environment.production.ts                        # Entorno cloud (https://taller-mecanico-evn5.onrender.com)
        └── app/
            ├── app.config.ts                                    # Registro de Router y HttpClient con interceptores funcionales
            ├── app.routes.ts                                    # Rutas con Lazy Loading (loadComponent), guards y 404
            ├── components/                                      # Componentes reutilizables (layout, toasts)
            ├── guards/                                          # auth.guard.ts, role.guard.ts
            ├── interceptors/                                    # auth.interceptor.ts (Bearer), error.interceptor.ts (4xx/5xx)
            ├── models/                                          # Interfaces TypeScript alineadas con la API REST
            ├── pages/                                           # Vistas (login, dashboard, clientes, vehiculos, ordenes, mecanicos, usuarios, historial, reportes, exportar, no-encontrado)
            ├── services/                                        # auth, cliente, vehiculo, orden, dashboard, notificacion
            └── utils/                                           # Mapeador centralizado de errores HTTP (http-error.ts)
```

---
*Universidad Tecnológica del Perú (UTP) — Ciclo 2026*
