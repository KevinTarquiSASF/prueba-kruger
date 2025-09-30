✅ Sistema de Gestión de Tareas
📋 Descripción

Sistema completo de gestión de tareas colaborativas desarrollado como evaluación técnica para Desarrollador Full Stack.
Implementa una arquitectura moderna con Spring Boot (backend) y Next.js (frontend), autenticación con JWT, control de acceso por roles y despliegue con Docker.

🎯 Objetivo

Demostrar la capacidad de diseñar, implementar y desplegar una aplicación full stack segura, modular y documentada que incluya:

✅ API RESTful completa con Spring Boot + Spring Security

✅ Frontend Next.js con rutas protegidas

✅ Autenticación JWT y control de roles (ADMIN/USER)

✅ Base de datos relacional con persistencia JPA

✅ Documentación Swagger/OpenAPI

✅ Despliegue con Docker Compose

✅ UI moderna y responsive con Tailwind CSS

🏗️ Arquitectura
Backend

Java 17 + Spring Boot 3.5

Spring Security + JWT

Spring Data JPA + PostgreSQL

BCrypt para contraseñas

Swagger/OpenAPI 3

Maven

Frontend

Next.js 15 + React 19 + TypeScript

Tailwind CSS

Fetch API para consumo de endpoints

LocalStorage para token de sesión

DevOps

Docker + Docker Compose

PostgreSQL en contenedor

Multi-stage builds en Dockerfile

📡 API Endpoints
🔐 Autenticación
POST /auth/register   # Registrar usuario
POST /auth/login      # Iniciar sesión (devuelve token + usuario)

📋 Gestión de Tareas
GET    /tasks           # Listar tareas
POST   /tasks           # Crear tarea (USER o ADMIN)
GET    /tasks/{id}      # Obtener detalle
PUT    /tasks/{id}      # Actualizar tarea (creador o ADMIN)
DELETE /tasks/{id}      # Eliminar tarea (solo ADMIN)

👥 Gestión de Usuarios
GET    /usuario           # Listar usuarios (ADMIN)
POST   /usuario           # Crear usuario (ADMIN)
GET    /usuario/{id}      # Obtener usuario por ID (ADMIN)

🔑 Roles y Permisos
Funcionalidad	USER	ADMIN
Tareas		
Crear tarea propia	✅	✅
Ver mis tareas	✅	✅
Editar mis tareas	✅	✅
Eliminar tarea	❌	✅
Ver todas las tareas	❌	✅
Asignar tarea a otro usuario	❌	✅
Usuarios		
Ver usuarios	❌	✅
Crear usuarios	❌	✅
🚀 Instalación y Ejecución
Prerrequisitos

Docker y Docker Compose

Puertos disponibles: 3000 (Frontend), 8080 (Backend), 5432 (PostgreSQL)

🐳 Ejecución con Docker Compose
docker-compose up --build


Frontend: http://localhost:3000

Backend API: http://localhost:8080

Swagger UI: http://localhost:8080/swagger-ui.html

Desarrollo local
Backend
./mvnw spring-boot:run

Frontend
npm install
npm run dev

🔐 Credenciales de prueba
Usuario	Contraseña	Rol
admin	admin123	ADMIN
user	user123	USER
📚 Ejemplo de uso API
Iniciar Sesión
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'


Respuesta:

{
  "token": "eyJhbGciOiJIUzI1NiIs...",
  "user": {
    "id": 1,
    "username": "admin",
    "rol": "ADMIN"
  }
}

🌐 Estructura del Proyecto
tareas-app/
├── docker-compose.yml
├── Backend/
│   ├── pom.xml
│   └── src/main/java/com/tarea/api/
│       ├── controller/
│       ├── entities/
│       ├── dto/
│       ├── repository/
│       ├── service/
│       └── config/
└── Frontend/
    ├── package.json
    └── src/
        ├── app/
        │   ├── login/
        │   └── admin/
        ├── components/
        └── interface/

📈 Evaluación
Criterio	Estado
API REST Backend	✅
Autenticación JWT	✅
Control de roles	✅
Frontend protegido	✅
Swagger UI	✅
Docker Compose	✅
Validaciones	✅
Tests básicos	⚠️
👨‍💻 Autor

Kevin Tarqui
Desarrollador Full Stack