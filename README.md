# silva-post2-u8 · Unidad 8: Persistencia con JPA/Hibernate

**Programación Web – Ingeniería de Sistemas – UDES 2026**

---

## Descripción

Sistema de gestión académica que implementa una relación **@ManyToMany** bidireccional
entre las entidades `Curso` y `Estudiante` usando **Spring Data JPA + Hibernate + MySQL**.

## Funcionalidad

- Listado de cursos con estudiantes inscritos.
- Inscripción y desinscripción de estudiantes en cursos.
- Listado de estudiantes con sus cursos asociados.
- Búsqueda por criterio adicional con `q` en cursos y estudiantes.

---

## Diagrama ER

```
┌─────────────┐         ┌──────────────────┐         ┌──────────────┐
│   cursos    │         │ curso_estudiante  │         │ estudiantes  │
├─────────────┤         ├──────────────────┤         ├──────────────┤
│ id (PK)     │──┐  ┌──│ curso_id (FK)     │         │ id (PK)      │
│ nombre      │  └──┘  │ estudiante_id (FK)│──┐  ┌──│ nombre       │
│ creditos    │         └──────────────────┘  └──┘  │ apellido     │
└─────────────┘                                      │ correo       │
                                                     └──────────────┘
```

- Un **Curso** puede tener múltiples **Estudiantes** (N:M).
- Un **Estudiante** puede estar inscrito en múltiples **Cursos**.
- La tabla de unión `curso_estudiante` es generada automáticamente por Hibernate
  gracias a `@JoinTable` en la entidad `Curso` (lado propietario).

---

## Estructura del proyecto

```
src/main/java/com/universidad/estudiantes/
├── EstudiantesApplication.java
├── controller/
│   ├── CursoController.java
│   ├── EstudianteController.java
│   └── HomeController.java
├── model/
│   ├── Curso.java          ← @ManyToMany propietario + @JoinTable
│   └── Estudiante.java     ← @ManyToMany(mappedBy="estudiantes")
├── repository/
│   ├── CursoRepository.java        ← JOIN FETCH para evitar N+1
│   └── EstudianteRepository.java   ← JOIN FETCH para evitar N+1
└── service/
    ├── CursoService.java       ← inscribirEstudiante / desinscribirEstudiante
    └── EstudianteService.java

src/main/resources/
├── application.properties
├── static/css/styles.css
└── templates/
    ├── cursos/
    │   ├── lista.html
    │   ├── formulario.html
    │   └── inscribir.html
    └── estudiantes/
        ├── lista.html
        └── formulario.html
```

---

## Decisiones técnicas clave

| Aspecto | Solución implementada |
|---|---|
| Relación N:M | `@ManyToMany` + `@JoinTable` en `Curso` (propietario) |
| Lado inverso | `@ManyToMany(mappedBy="estudiantes")` en `Estudiante` |
| Sincronización bidireccional | Helper methods `agregarEstudiante()` / `quitarEstudiante()` en `Curso` |
| Problema N+1 | `LEFT JOIN FETCH` en todas las queries del repositorio |
| Inyección de dependencias | Por constructor (recomendado por Spring) |

---

## Prerrequisitos

- Java 17+
- Maven 3.8+
- MySQL 8.x corriendo en `localhost:3306`

---

## Configuración y ejecución

### 1. Crear la base de datos

```sql
CREATE DATABASE estudiantes_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. Ajustar credenciales

Editar `src/main/resources/application.properties`:

```properties
spring.datasource.username=TU_USUARIO
spring.datasource.password=TU_PASSWORD
```

### 3. Ejecutar

```bash
./mvnw spring-boot:run
```

Hibernate creará las tablas automáticamente (`ddl-auto=update`).

### 4. Acceder a la aplicación

| URL | Descripción |
|---|---|
| http://localhost:8080/ | Redirige a /cursos |
| http://localhost:8080/cursos | Listado de cursos con estudiantes inscritos |
| http://localhost:8080/cursos?q=java | Buscar cursos por nombre |
| http://localhost:8080/cursos/nuevo | Crear nuevo curso |
| http://localhost:8080/cursos/{id}/inscribir | Gestionar inscripciones del curso |
| http://localhost:8080/estudiantes | Listado de estudiantes con sus cursos |
| http://localhost:8080/estudiantes?q=ana | Buscar estudiantes por nombre, apellido o correo |
| http://localhost:8080/estudiantes/nuevo | Crear nuevo estudiante |

---

## Verificación en MySQL (Checkpoints)

```sql
-- Checkpoint 1: verificar tablas generadas
SHOW TABLES;
DESCRIBE curso_estudiante;

-- Checkpoint 2: ver inscripciones
SELECT * FROM curso_estudiante;

-- Checkpoint 3: verificar eliminación parcial
-- (el estudiante sigue en 'estudiantes', la fila desaparece de 'curso_estudiante')
SELECT * FROM estudiantes;
SELECT * FROM curso_estudiante;
```

---

## Commits sugeridos

```
git commit -m "feat: agrega entidad Curso con @ManyToMany y @JoinTable"
git commit -m "feat: configura relación bidireccional y helper methods"
git commit -m "feat: agrega CursoController y vistas de inscripción"
```

## Capturas

### Crear curso

![Crear curso](capturas/CrearCurso.png)

### Lista de cursos

![Lista de cursos](capturas/ListaCursos.png)

### Inscribir estudiante

![Inscribir estudiante](capturas/InscribirEst.png)

### Tabla curso_estudiante en MySQL

Pendiente de agregar captura de Workbench con el resultado de:

```sql
SELECT * FROM curso_estudiante;
```
