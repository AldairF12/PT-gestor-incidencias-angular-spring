# 🖥️ Sistema de Gestión de Incidencias TI

> Prueba Técnica — Implementación Full-Stack profesional con Angular + Spring Boot + PostgreSQL

---

## 📋 Descripción

Sistema web para la gestión del ciclo de vida de incidencias de soporte TI. Permite a colaboradores reportar problemas y al equipo de soporte gestionar, priorizar y resolver tickets con trazabilidad completa.

## 🏗️ Arquitectura

```
┌─────────────────┐    HTTP/REST    ┌──────────────────┐    JDBC    ┌─────────────┐
│  Angular 21     │ ─────────────► │  Spring Boot 4   │ ─────────► │ PostgreSQL  │
│  (Port 4200)    │  Bearer JWT     │  (Port 8080)     │            │ (Port 5432) │
└─────────────────┘                └──────────────────┘            └─────────────┘
```

## 🚀 Stack Tecnológico

| Capa | Tecnología |
|------|-----------|
| Frontend | Angular 21 + Standalone Components + Signals |
| Backend | Spring Boot 4.1 + Spring Security 6 + JWT |
| Base de Datos | PostgreSQL 16 |
| Seguridad | JWT (JJWT 0.12) + BCrypt |
| Contenedores | Docker + Docker Compose |

## ✨ Funcionalidades

### Backend
- ✅ **CRUD completo** de Incidencias (POST, GET, PUT, DELETE)
- ✅ **Filtros** por estado y prioridad (`?estado=ABIERTO&prioridad=ALTA`)
- ✅ **Dashboard** con métricas en tiempo real
- ✅ **Comentarios/Bitácora** por incidencia
- ✅ **Autenticación JWT** stateless
- ✅ **Control de roles** — DELETE solo para ADMIN
- ✅ **Auditoría automática** con `@CreationTimestamp` y `@UpdateTimestamp`
- ✅ **Fecha de cierre automática** al pasar estado a CERRADO
- ✅ **Validaciones** con Bean Validation (`@NotBlank`, `@Size`)
- ✅ **Manejo centralizado de excepciones** (`@RestControllerAdvice`)
- ✅ **DTOs** para desacoplar API de entidades JPA
- ✅ **Data seeder** con usuarios y datos de prueba

### Frontend
- ✅ **Login** con Reactive Forms y validaciones
- ✅ **Dashboard visual** con KPI cards por estado y prioridad
- ✅ **Tabla de incidencias** con skeleton loader
- ✅ **Filtros** interactivos por estado y prioridad
- ✅ **Modal crear/editar** con validación reactiva
- ✅ **Vista de detalle** con bitácora de comentarios
- ✅ **JWT Interceptor** automático en todas las peticiones
- ✅ **Auth Guard** para rutas protegidas
- ✅ **Notificaciones toast** reactivas con Angular Signals
- ✅ **Diseño dark mode** premium con animaciones

## ⚡ Inicio Rápido

### Opción 1: Docker Compose (Recomendado)
```bash
docker-compose up --build
```
- Frontend: http://localhost
- Backend API: http://localhost:8080
- PostgreSQL: localhost:5432

### Opción 2: Desarrollo Local

**Backend:**
```bash
cd backend
# Requiere JDK 17 y PostgreSQL corriendo
$env:JAVA_HOME = "C:\Users\Hp\.jdks\ms-17.0.19"
.\mvnw.cmd spring-boot:run
```

**Frontend:**
```bash
cd frontend
npm install
ng serve
# http://localhost:4200
```

## 🔑 Credenciales por defecto

| Rol | Usuario | Contraseña | Permisos |
|-----|---------|-----------|---------|
| Admin | `admin` | `admin123` | CRUD completo + eliminación |
| Soporte | `soporte` | `soporte123` | Crear, editar, comentar |

## 📡 API REST

| Método | Endpoint | Descripción | Auth |
|--------|---------|-------------|------|
| POST | `/api/auth/login` | Autenticación JWT | Pública |
| GET | `/api/incidencias` | Listar (filtros opcionales) | JWT |
| GET | `/api/incidencias/dashboard` | Métricas del dashboard | JWT |
| GET | `/api/incidencias/{id}` | Detalle de incidencia | JWT |
| POST | `/api/incidencias` | Crear incidencia | JWT |
| PUT | `/api/incidencias/{id}` | Actualizar incidencia | JWT |
| DELETE | `/api/incidencias/{id}` | Eliminar incidencia | ADMIN |
| POST | `/api/incidencias/{id}/comentarios` | Agregar comentario | JWT |
| GET | `/api/incidencias/{id}/comentarios` | Listar comentarios | JWT |

**Ejemplo de filtros:**
```
GET /api/incidencias?estado=ABIERTO
GET /api/incidencias?prioridad=ALTA
GET /api/incidencias?estado=EN_PROCESO&prioridad=MEDIA
```

## 🗄️ Modelo de Datos

```sql
Usuario (id, username, password, rol)
  └── Incidencia (id, titulo, descripcion, prioridad, estado,
                  fecha_registro, fecha_cierre, fecha_actualizacion, usuario_id)
        └── Comentario (id, comentario, fecha, incidencia_id, usuario_id)
```

**Enums:**
- **Roles:** `ADMIN`, `SOPORTE`
- **Estados:** `ABIERTO`, `EN_PROCESO`, `CERRADO`
- **Prioridades:** `ALTA`, `MEDIA`, `BAJA`

## 🏛️ Estructura del Proyecto

```
PT Gestor de incidencias/
├── docker-compose.yml
├── backend/
│   ├── src/main/java/com/example/incidencias/
│   │   ├── config/        # SecurityConfig, DataInitializer
│   │   ├── controller/    # AuthController, IncidenciaController
│   │   ├── dto/           # Request/Response DTOs
│   │   ├── entity/        # JPA Entities + Enums
│   │   ├── exception/     # GlobalExceptionHandler
│   │   ├── repository/    # JPA Repositories
│   │   ├── security/      # JwtUtil, JwtAuthFilter
│   │   └── service/       # AuthService, IncidenciaService
│   └── Dockerfile
└── frontend/
    ├── src/app/
    │   ├── core/
    │   │   ├── guards/      # authGuard
    │   │   ├── interceptors/ # jwtInterceptor
    │   │   ├── models/      # TypeScript interfaces
    │   │   └── services/    # AuthService, IncidenciaService, ToastService
    │   ├── features/
    │   │   ├── login/       # LoginComponent
    │   │   ├── dashboard/   # DashboardComponent
    │   │   └── incidencias/ # IncidenciasComponent
    │   └── shared/
    │       ├── layout/      # Sidebar + RouterOutlet
    │       └── toast-container/
    ├── nginx.conf
    └── Dockerfile
```

## 🔮 Mejoras Futuras

- Despliegue en **AWS EC2 / Elastic Beanstalk**
- Monitoreo con **Spring Actuator + Prometheus + Grafana**
- Notificaciones por **email** para incidencias críticas
- **Paginación** en la lista de incidencias
- Módulo de **reportes PDF** exportables

---

*Desarrollado como prueba técnica de ingreso — Stack: Angular 21 + Spring Boot 4 + PostgreSQL 16*
