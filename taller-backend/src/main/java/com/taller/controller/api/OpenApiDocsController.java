package com.taller.controller.api;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
public class OpenApiDocsController {

    @GetMapping(value = "/v3/api-docs", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> getOpenApiDocs() {
        Map<String, Object> openApi = new LinkedHashMap<>();
        openApi.put("openapi", "3.0.1");

        // Info
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("title", "API RESTful - Sistema Web Taller Mecánico");
        info.put("description", "Documentación interactiva OpenAPI 3 / Swagger para los endpoints del backend en Spring Boot 3. Autenticación Stateless con JWT y control de acceso basado en roles (ADMIN, MECANICO, CLIENTE).");
        info.put("version", "1.0.0");
        openApi.put("info", info);

        // Servers (URL relativa para funcionar tanto en localhost como en Render HTTPS)
        openApi.put("servers", List.of(
                Map.of("url", "/", "description", "Servidor Actual (Local o Cloud HTTPS)")
        ));

        // Tags
        openApi.put("tags", List.of(
                Map.of("name", "Publico", "description", "Endpoints públicos de verificación"),
                Map.of("name", "Autenticacion", "description", "Inicio de sesión y emisión de tokens JWT"),
                Map.of("name", "Clientes", "description", "Operaciones CRUD sobre clientes"),
                Map.of("name", "Vehiculos", "description", "Operaciones CRUD y búsqueda de vehículos por placa"),
                Map.of("name", "Ordenes", "description", "Gestión operativa de órdenes de servicio y mantenimientos"),
                Map.of("name", "Usuarios", "description", "Gestión administrativa de usuarios y roles")
        ));

        // Security requirement global
        openApi.put("security", List.of(
                Map.of("BearerAuth", Collections.emptyList())
        ));

        // Paths
        Map<String, Object> paths = new LinkedHashMap<>();

        // GET /api/public/ping
        paths.put("/api/public/ping", Map.of(
                "get", Map.of(
                        "tags", List.of("Publico"),
                        "summary", "Verificación de estado de la API (Ping)",
                        "security", Collections.emptyList(),
                        "responses", Map.of(
                                "200", Map.of("description", "API activa y respondiendo")
                        )
                )
        ));

        // POST /api/auth/login
        paths.put("/api/auth/login", Map.of(
                "post", Map.of(
                        "tags", List.of("Autenticacion"),
                        "summary", "Inicio de sesión de usuarios y emisión de JWT",
                        "security", Collections.emptyList(),
                        "requestBody", Map.of(
                                "required", true,
                                "content", Map.of("application/json", Map.of(
                                        "schema", Map.of("type", "object",
                                                "properties", Map.of(
                                                        "username", Map.of("type", "string", "example", "admin"),
                                                        "password", Map.of("type", "string", "example", "1234")
                                                ),
                                                "required", List.of("username", "password")
                                        )
                                ))
                        ),
                        "responses", Map.of(
                                "200", Map.of("description", "Autenticación exitosa con JWT"),
                                "401", Map.of("description", "Credenciales incorrectas")
                        )
                )
        ));

        // Clientes: GET, POST
        paths.put("/api/clientes", Map.of(
                "get", Map.of(
                        "tags", List.of("Clientes"),
                        "summary", "Listar todos los clientes registrados",
                        "responses", Map.of("200", Map.of("description", "Lista de clientes"))
                ),
                "post", Map.of(
                        "tags", List.of("Clientes"),
                        "summary", "Registrar nuevo cliente",
                        "requestBody", Map.of(
                                "required", true,
                                "content", Map.of("application/json", Map.of(
                                        "schema", Map.of("type", "object",
                                                "properties", Map.of(
                                                        "dni", Map.of("type", "string", "example", "71234567"),
                                                        "nombre", Map.of("type", "string", "example", "Juan Pérez"),
                                                        "telefono", Map.of("type", "string", "example", "987654321"),
                                                        "email", Map.of("type", "string", "example", "juan@gmail.com")
                                                ),
                                                "required", List.of("dni", "nombre")
                                        )
                                ))
                        ),
                        "responses", Map.of(
                                "201", Map.of("description", "Cliente creado exitosamente"),
                                "400", Map.of("description", "Datos inválidos"),
                                "409", Map.of("description", "Conflicto: DNI ya registrado")
                        )
                )
        ));

        // Clientes: GET, PUT, DELETE by id
        paths.put("/api/clientes/{id}", Map.of(
                "get", Map.of(
                        "tags", List.of("Clientes"),
                        "summary", "Obtener detalle de un cliente por ID",
                        "parameters", List.of(Map.of("name", "id", "in", "path", "required", true, "schema", Map.of("type", "integer"))),
                        "responses", Map.of("200", Map.of("description", "Detalle del cliente"), "404", Map.of("description", "Cliente no encontrado"))
                ),
                "put", Map.of(
                        "tags", List.of("Clientes"),
                        "summary", "Actualizar cliente existente",
                        "parameters", List.of(Map.of("name", "id", "in", "path", "required", true, "schema", Map.of("type", "integer"))),
                        "responses", Map.of("200", Map.of("description", "Cliente actualizado"), "404", Map.of("description", "No encontrado"))
                ),
                "delete", Map.of(
                        "tags", List.of("Clientes"),
                        "summary", "Eliminar cliente por ID",
                        "parameters", List.of(Map.of("name", "id", "in", "path", "required", true, "schema", Map.of("type", "integer"))),
                        "responses", Map.of("204", Map.of("description", "Cliente eliminado"), "404", Map.of("description", "No encontrado"))
                )
        ));

        // Vehiculos: GET, POST
        paths.put("/api/vehiculos", Map.of(
                "get", Map.of(
                        "tags", List.of("Vehiculos"),
                        "summary", "Listar todos los vehículos registrados",
                        "responses", Map.of("200", Map.of("description", "Lista de vehículos"))
                ),
                "post", Map.of(
                        "tags", List.of("Vehiculos"),
                        "summary", "Registrar nuevo vehículo",
                        "responses", Map.of("201", Map.of("description", "Vehículo registrado"))
                )
        ));

        paths.put("/api/vehiculos/buscar", Map.of(
                "get", Map.of(
                        "tags", List.of("Vehiculos"),
                        "summary", "Buscar vehículo por placa",
                        "parameters", List.of(Map.of("name", "placa", "in", "query", "required", true, "schema", Map.of("type", "string", "example", "ABC-123"))),
                        "responses", Map.of("200", Map.of("description", "Vehículo encontrado"), "404", Map.of("description", "No encontrado"))
                )
        ));

        // Ordenes: GET, POST
        paths.put("/api/ordenes", Map.of(
                "get", Map.of(
                        "tags", List.of("Ordenes"),
                        "summary", "Listar órdenes de trabajo",
                        "responses", Map.of("200", Map.of("description", "Lista de órdenes"))
                ),
                "post", Map.of(
                        "tags", List.of("Ordenes"),
                        "summary", "Crear nueva orden de trabajo",
                        "responses", Map.of("201", Map.of("description", "Orden creada exitosamente"))
                )
        ));

        openApi.put("paths", paths);

        // Components (Security Schemes)
        Map<String, Object> components = new LinkedHashMap<>();
        components.put("securitySchemes", Map.of(
                "BearerAuth", Map.of(
                        "type", "http",
                        "scheme", "bearer",
                        "bearerFormat", "JWT",
                        "description", "Ingrese el token JWT obtenido del endpoint /api/auth/login"
                )
        ));
        openApi.put("components", components);

        return ResponseEntity.ok(openApi);
    }
}
