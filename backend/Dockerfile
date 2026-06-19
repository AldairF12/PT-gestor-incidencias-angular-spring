# ============================================
#  Dockerfile — Backend Spring Boot
#  Multi-stage build para imagen mínima
# ============================================

# Etapa 1: Compilación con Maven + JDK 17
FROM eclipse-temurin:17-jdk-alpine AS builder

WORKDIR /app
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .

# Descargar dependencias primero (cache de Docker)
RUN chmod +x mvnw && ./mvnw dependency:go-offline -q

COPY src ./src

# Compilar y empaquetar sin tests
RUN ./mvnw package -DskipTests -q

# -----------------------------------------------
# Etapa 2: Imagen de ejecución mínima con JRE 17
# -----------------------------------------------
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Crear usuario no-root por seguridad
RUN addgroup -S spring && adduser -S spring -G spring

COPY --from=builder /app/target/*.jar app.jar

USER spring

EXPOSE 8080

# Health check para Docker Compose
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD wget -qO- http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "-Dspring.profiles.active=docker", "app.jar"]
