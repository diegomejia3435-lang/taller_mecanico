# Colección Postman - API REST Taller Mecánico

Esta carpeta contiene la colección oficial de peticiones y pruebas automatizadas para la API REST del Sistema Web de Taller Mecánico, conforme a los lineamientos y rúbricas del curso **Desarrollo Web Integrado**.

---

## 📁 Archivos Incluidos

1. **`TallerMecanico_API.postman_collection.json`**: Colección con 17 peticiones HTTP estructuradas, tests de aserción (`pm.test`), pruebas por rol y captura dinámica de tokens JWT.
2. **`TallerMecanico_Local.postman_environment.json`**: Archivo de entorno local (`baseUrl: http://localhost:8080`, variables de tokens y de entidades).

---

## 🚀 Instrucciones de Importación y Uso en Postman

1. **Abrir Postman** en tu equipo.
2. Hacer clic en **Import** (esquina superior izquierda).
3. Seleccionar los dos archivos JSON de esta carpeta:
   - `TallerMecanico_API.postman_collection.json`
   - `TallerMecanico_Local.postman_environment.json`
4. En el selector de entornos (arriba a la derecha), seleccionar: **`Taller Mecánico - Entorno Local`**.

---

## 🔄 Ejecución de Pruebas Automatizadas (Collection Runner)

Para ejecutar toda la suite de pruebas de forma secuencial:
1. Hacer clic derecho sobre la colección **`Taller Mecánico API`** ➔ **Run collection**.
2. Verificar que el orden de ejecución sea:
   - **00. Public - Ping** (Verifica `status 200` y disponibilidad de la API).
   - **01. Auth - Login Admin** (Obtiene JWT y lo guarda automáticamente en `{{adminToken}}`).
   - **02. Seguridad - GET Clientes sin Token** (Espera `401 Unauthorized`).
   - **03. Auth - Login Mecánico** (Obtiene JWT de mecánico `{{mecanicoToken}}`).
   - **04. Seguridad - POST Cliente con Rol Mecánico** (Espera `403 Forbidden`).
   - **05–09. CRUD Clientes con Admin** (Tests `201 Created`, `Location header`, `PUT`, `DELETE 204`).
   - **10–12. Consultas JPQL Especializadas** (Filtros por nombre, vehículo, agrupación).
   - **13. Transaccionalidad / Rollback** (Simula fallo y verifica rollback atómico).
   - **14. Verificación de CORS Preflight** (Petición `OPTIONS` simulando navegador `http://localhost:4200`).
3. Hacer clic en **Run Taller Mecánico API**.
4. **Resultado esperado:** 100% de tests aprobados (`passed`).
