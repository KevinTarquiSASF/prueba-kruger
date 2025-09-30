# Evaluación Técnica – Desarrollador Full Stack (Java + Spring Boot | React)

## Contexto  
Se requiere desarrollar un **sistema de gestión de tareas colaborativas** con **autenticación y control de acceso basado en roles (JWT)**.  
El objetivo es evaluar tu capacidad de **diseñar, desarrollar, documentar y desplegar** una aplicación siguiendo buenas prácticas de ingeniería de software.

---

## Requerimientos

### 1. Backend (Spring Boot)
- API RESTful con:
  - `POST /auth/register` → registro de usuario (username, password, rol).
  - `POST /auth/login` → autenticación con JWT.

  - `POST /tasks` → crear tarea (**USER** o **ADMIN**).
  - `GET /tasks` → listar tareas (autenticados).
  - `GET /tasks/{id}` → obtener detalle (autenticados).
  - `PUT /tasks/{id}` → actualizar (creador o **ADMIN**).
  - `DELETE /tasks/{id}` → eliminar (solo **ADMIN**).
- Persistencia en DB relacional (H2/PostgreSQL/MySQL).
- **Roles**:
  - `ADMIN`: CRUD completo.
  - `USER`: CRUD parcial (sin eliminar, solo edita propias).
- Seguridad con **Spring Security + JWT**, passwords con **BCrypt**.
- Documentar API con **Swagger/OpenAPI**.

---

### 2. Frontend (React)
- Pantallas:
  - **Login/Register** con persistencia de sesión (JWT).
  - **Dashboard de tareas**: listar, crear, editar (según permisos), eliminar (ADMIN).
- Validaciones en formularios.
- Manejo de rutas privadas/protegidas.
- Componentes reutilizables y servicios HTTP.
- UI **responsive y ordenada**.

---

### 3. Pruebas
- **Backend**:
  - JUnit/Mockito para servicios y controladores.
  - Cobertura mínima recomendada: **60%**.
- **Frontend**:
  - Unit tests con Jest/RTL (React).
  - Al menos 1 test de integración (ej: login + creación de tarea).

---

### 4. Documentación
- **README.md** con:
  - Instalación y ejecución (backend + frontend).
  - Arquitectura del sistema.
  - Descripción de roles y permisos.
  - Ejemplos de llamadas a la API (curl o Postman).
- API navegable vía **Swagger/OpenAPI**.

---

### 5. Despliegue
- **Dockerfile** para backend y frontend.
- **docker-compose.yml** para levantar:
  - Backend
  - Frontend
  - Base de datos
- Opcional: despliegue en algún servicio gratuito (Heroku, Render, Railway, Netlify, Vercel).

---

## Criterios de Evaluación y Puntaje

| Ítem                    | Detalle                                                                 | Puntaje Máximo |
|-------------------------|-------------------------------------------------------------------------|----------------|
| **Funcionalidad Backend** | Endpoints, seguridad (JWT + roles), validaciones, manejo de excepciones | **25 pts**     |
| **Funcionalidad Frontend** | Pantallas, rutas protegidas, consumo API, validaciones, responsive      | **25 pts**     |
| **Pruebas**              | Unitarias (backend y frontend), integración mínima                      | **15 pts**     |
| **Documentación**        | README claro, Swagger/OpenAPI, ejemplos de uso                          | **10 pts**     |
| **Despliegue**           | Docker funcional, facilidad de ejecución, opcional despliegue online    | **15 pts**     |
| **Buenas prácticas**     | Código limpio, arquitectura en capas, commits claros, uso de DTOs        | **10 pts**     |
| **Total**               |                                                                         | **100 pts**    |

---

## Consideraciones
- La solución debe poder ejecutarse localmente con **un solo comando** (`docker-compose up`).  
- Se valorará la **calidad y claridad del código** sobre la complejidad.
