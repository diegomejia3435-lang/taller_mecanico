# ==============================================================================
# Dockerfile Multi-Stage para Spring Boot 3 (Java 21) - UTP Semana 17 / Render
# ==============================================================================

# Etapa 1: Compilación con Maven y JDK 21
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /build

# Copiar descriptores de Maven y código fuente
COPY pom.xml .
COPY src ./src

# Compilar empaquetado JAR ejecutable omitiendo pruebas unitarias
RUN mvn clean package -DskipTests -B -q

# Etapa 2: Runtime ligero con JRE 21 (Eclipse Temurin)
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Usuario de seguridad no root (Buenas prácticas OWASP)
RUN addgroup --system spring && adduser --system --ingroup spring spring
USER spring:spring

# Copiar el JAR empaquetado desde la etapa de compilación
COPY --from=build /build/target/*.jar app.jar

# Configuración de puerto para Render / Cloud
ENV PORT=8080
ENV SPRING_PROFILES_ACTIVE=prod
EXPOSE 8080

# Parámetros de ejecución optimizados (Spring Boot lee server.port=${PORT:8080})
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "/app/app.jar"]
