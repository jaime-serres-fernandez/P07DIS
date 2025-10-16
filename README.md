[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/mVSwOaFO)
# P7 · Microservicio REST con Spring Boot (Students & Subjects & Enrollments)

## ¿Qué vas a aprender?
- Crear un **microservicio REST** con **Spring Boot** + **Maven**.
- Implementar **CRUDs** de `Students`, `Subjects` y `Enrollments` con endpoints HTTP.
- Persistir datos en **archivos JSON** (lo trabajaste en P5).
- Probar tu API con Thunder Client.
- Aplicar **Git Flow** en el desarrollo de funcionalidades.


---

## 0) Requisitos
- **Java 21** (Corretto recomendado).
- **Maven**.
- Visual Studio Code con extensiones de Java y Thunder Client.

---

## 1) Clona y abre el proyecto
Este repo ya contiene una base funcional. Tu trabajo será **completar** o **mejorar** las partes que se indican.

```bash
mvn -q package
mvn -q spring-boot:run
```
La API expone `http://localhost:8080/api/students`.

---

## 2) Endpoints
- `GET /api/students` → lista todos.
- `GET /api/students/{id}` → obtiene uno.
- `POST /api/students` → crea (body JSON).
- `PUT /api/students/{id}` → actualiza.
- `DELETE /api/students/{id}` → elimina.

## Prueba los Endpoints con Thunder Client
- Abre la extensión en Visual Studio Code, y pincha en "New Request"
- Empieza probando un GET en "http://localhost:8080/api/students"
    1. Listar todos los estudiantes
    Method: GET
    URL: http://localhost:8080/api/students
    Body: (no aplica)
    Esperado: Respuesta 200 con un array JSON de estudiantes.

    2. Obtener un estudiante por ID
    Method: GET
    URL: http://localhost:8080/api/students/1
    Body: (no aplica)
    Esperado: Respuesta 200 con el estudiante cuyo id sea 1.

    3. Crear un nuevo estudiante (pon los datos json en el **Body** en el thunder client )
        Method: POST
        URL: http://localhost:8080/api/students
        Headers:
        Content-Type: application/json
        Body (JSON):
    ```bash
        {
            "id": 99,
            "name": "New Student",
            "email": "new@student.com"
        }
    ```
    Esperado: Respuesta 201 con el objeto creado.

4. Actualizar un estudiante existente
    Method: PUT
    URL: http://localhost:8080/api/students/99
    Headers:
    Content-Type: application/json
    Body (JSON):
    ```bash
        {
            "name": "Updated Student",
            "email": "updated@student.com"
        }
    ```
    Esperado: Respuesta 200 con el objeto actualizado.

> **Notas**
> - Las validaciones básicas se hacen con `jakarta.validation` (name/email obligatorios, email válido).
> - El repositorio persiste automáticamente en `./data/students.json`.

---

## 3) Estructura del proyecto
```
.
├─ data/students.json
├─ pom.xml
├─ src/main/java/com/ufv/dis/p7
│  ├─ StudentsApplication.java
│  ├─ api/
│  │  ├─ ApiError.java
│  │  ├─ GlobalExceptionHandler.java
│  │  └─ NotFoundException.java
│  ├─ controller/StudentController.java
│  ├─ model/Student.java
│  ├─ repository/StudentFileRepository.java
│  └─ service/StudentService.java
└─ src/main/resources/application.properties
```

---

## 4) Git Flow - Metodología de Desarrollo

Esta práctica debe realizarse utilizando **Git Flow** para organizar el desarrollo en features. Deberás crear y desarrollar las siguientes **features**:

### Features de la PARTE 1 (Guiada - Students & Subjects):
1. **feature/students-crud** - Implementar y completar el CRUD de Students
2. **feature/subjects-model-repository** - Crear modelo Subject y repository  
3. **feature/subjects-service-controller** - Implementar service y controller de Subjects

### Features de la PARTE 2 (Independiente - Enrollments):
4. **feature/enrollments-model** - Crear modelo Enrollment y validaciones
5. **feature/enrollments-crud** - Implementar CRUD completo de Enrollments  
6. **feature/enrollments-business-logic** - Añadir lógica de negocio (límites, validaciones extra)

**Proceso Git Flow:**
- Crea cada feature desde `develop`
- Desarrolla completamente la funcionalidad en la rama feature
- Haz merge a `develop` cuando esté terminada
- Al final, merge `develop` a `master`

> **Nota:** No es necesario que incluyas los comandos Git en la entrega, pero sí debes seguir esta estructura de branches y commits organizados.

---

## 5) Qué se evalúa (rubrica completa)

### Parte 1 - Funcionalidad Base (2.7/10):
- **CRUD Students**: GET all, POST create, GET by id, PUT update, DELETE.
- **CRUD Subjects**: GET all, POST create, GET by id, PUT update, DELETE.
- **Persistencia** en archivos JSON correcta.

### Git Flow (2.6/10):
- Estructura de branches correcta (features individuales).(RECUERDA git flow feature publish antes de finish)
- Commits organizados y descriptivos.
- Merge correcto de features a develop y develop a master.

### Parte 2 - Funcionalidad Ampliada (2.7/10):
- **CRUD Enrollments** completo y funcional.
- **Lógica de negocio** implementada correctamente.
- **Validaciones** y manejo de errores apropiado.

### Evidencias Thunder Client (2.0/10):
- **5 capturas específicas** de Thunder Client funcionando en VS Code.
- **Nombres exactos** requeridos (case sensitive).
- **Ubicación**: Carpeta `evidencias/` del repositorio.
- **⚠️ Sin evidencias = máximo 8/10 en la práctica**

---

## 6) Tips
- Si el puerto 8080 está ocupado, cambia `server.port` en `application.properties` **y** ajusta `BASE_URL` en `grades/p7.py`.
- Si usas Windows, evita rutas con espacios en el path del repo.
- Usa Thunder Client o Postman para probar más cómodo.

---

# PARTE 1: API de **Subjects** (Asignaturas) — Guía para el Alumno


## 0) Requisitos y punto de partida
- Proyecto de la **P7** funcionando (endpoints de `Students` OK).
- El servidor corriendo en `http://localhost:8080` (o el puerto que uses).

> **Consejo:** Si usas `spring-boot-devtools` (en el POM.XML), al **guardar** puede reiniciar automáticamente. Si no, **reinicia** el servidor tras cambios en el código.

---

## 1) Definir el **modelo** `Subject`
Crea la clase `Subject` en `src/main/java/com/ufv/dis/p7/model/Subject.java`:

```java
package com.ufv.dis.p7.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class Subject {
    @NotNull
    private Integer id;          // Identificador único

    @NotBlank
    private String code;         // Código de asignatura, p.ej. "DIS", "IP", "SO2"

    @NotBlank
    private String name;         // Nombre, p.ej. "Desarrollo e Integración de Software"

    @Min(1) @Max(30)
    private int ects;            // Créditos ECTS (1..30)

    public Subject() {}

    public Subject(Integer id, String code, String name, int ects) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.ects = ects;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getEcts() { return ects; }
    public void setEcts(int ects) { this.ects = ects; }
}
```

**Validaciones usadas:**
- `@NotNull` en `id` para que esté presente en **POST**.
- `@NotBlank` en `code` y `name` para que no vengan vacíos.
- `@Min/@Max` para limitar `ects` a un rango razonable.

---

## 2) Crear el **JSON** de datos iniciales
Crea `data/subjects.json` con contenido de ejemplo:

```json
[
  { "id": 1, "code": "DIS", "name": "Desarrollo e Integración de Software", "ects": 6 },
  { "id": 2, "code": "IP",  "name": "Introducción a la Programación",      "ects": 6 },
  { "id": 3, "code": "SO2", "name": "Sistemas Operativos II",               "ects": 6 }
]
```

Asegúrate de que la carpeta `data/` **existe** en la raíz del proyecto.

---

## 3) Configurar la **ruta** del archivo en `application.properties`
Añade (o confirma) esta línea en `src/main/resources/application.properties`:

```properties
dis.subjects.file=./data/subjects.json
```

> Puedes cambiar la ruta si lo necesitas, pero recuerda **crear el archivo** y que la aplicación tenga permisos de escritura.

---

## 4) Implementar el **Repository** (`SubjectFileRepository`)
Crea `src/main/java/com/ufv/dis/p7/repository/SubjectFileRepository.java` (basado en el de Students):

```java
package com.ufv.dis.p7.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufv.dis.p7.model.Subject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class SubjectFileRepository {

    private final ObjectMapper mapper = new ObjectMapper();
    private final Map<Integer, Subject> data = new ConcurrentHashMap<>();

    @Value("${dis.subjects.file:./data/subjects.json}")
    private String filePath;

    @PostConstruct
    public synchronized void init() {
        try {
            File f = new File(filePath);
            if (!f.exists()) {
                f.getParentFile().mkdirs();
                mapper.writeValue(f, new ArrayList<Subject>());
            }
            String json = new String(Files.readAllBytes(f.toPath()));
            List<Subject> list = mapper.readValue(json, new TypeReference<List<Subject>>(){});
            data.clear();
            for (Subject s : list) data.put(s.getId(), s);
        } catch (Exception e) {
            throw new RuntimeException("Cannot load subjects file: " + e.getMessage(), e);
        }
    }

    private synchronized void persist() {
        try {
            File f = new File(filePath);
            mapper.writerWithDefaultPrettyPrinter().writeValue(f, new ArrayList<>(data.values()));
        } catch (Exception e) {
            throw new RuntimeException("Cannot persist subjects file: " + e.getMessage(), e);
        }
    }

    public List<Subject> findAll() { return new ArrayList<>(data.values()); }
    public Optional<Subject> findById(int id) { return Optional.ofNullable(data.get(id)); }

    public Subject create(Subject s) {
        if (data.containsKey(s.getId()))
            throw new IllegalArgumentException("Subject with id " + s.getId() + " already exists");
        data.put(s.getId(), s);
        persist();
        return s;
    }

    public Subject update(int id, Subject s) {
        if (!data.containsKey(id))
            throw new NoSuchElementException("Subject with id " + id + " not found");
        s.setId(id); // el id de la URL manda
        data.put(id, s);
        persist();
        return s;
    }

    public void delete(int id) {
        if (!data.containsKey(id))
            throw new NoSuchElementException("Subject with id " + id + " not found");
        data.remove(id);
        persist();
    }
}
```

---

## 5) Implementar el **Service** (`SubjectService`)
Crea `src/main/java/com/ufv/dis/p7/service/SubjectService.java`:

```java
package com.ufv.dis.p7.service;

import com.ufv.dis.p7.model.Subject;
import com.ufv.dis.p7.repository.SubjectFileRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SubjectService {

    private final SubjectFileRepository repo;

    public SubjectService(SubjectFileRepository repo) {
        this.repo = repo;
    }

    public List<Subject> getAll() { return repo.findAll(); }
    public Subject getById(int id) { return repo.findById(id).orElse(null); }
    public Subject create(Subject s) { return repo.create(s); }
    public Subject update(int id, Subject s) { return repo.update(id, s); }
    public void delete(int id) { repo.delete(id); }
}
```

---

## 6) Exponer **endpoints** en el **Controller**
Crea `src/main/java/com/ufv/dis/p7/controller/SubjectController.java`:

```java
package com.ufv.dis.p7.controller;

import com.ufv.dis.p7.model.Subject;
import com.ufv.dis.p7.service.SubjectService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subjects")
public class SubjectController {

    private static final Logger log = LoggerFactory.getLogger(SubjectController.class);
    private final SubjectService service;

    public SubjectController(SubjectService service) {
        this.service = service;
    }

    @GetMapping
    public List<Subject> getAll() {
        log.info("GET /api/subjects");
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Subject> getById(@PathVariable("id") int id) {
        log.info("GET /api/subjects/{}", id);
        Subject s = service.getById(id);
        return (s == null) ? ResponseEntity.notFound().build() : ResponseEntity.ok(s);
    }

    @PostMapping
    public ResponseEntity<Subject> create(@Valid @RequestBody Subject s) {
        log.info("POST /api/subjects body={}", s.getName());
        Subject created = service.create(s);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Subject> update(@PathVariable("id") int id, @Valid @RequestBody Subject s) {
        log.info("PUT /api/subjects/{} body={}", id, s.getName());
        Subject updated = service.update(id, s);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") int id) {
        log.info("DELETE /api/subjects/{}", id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
```

> **Nota sobre el `id`:** en `PUT /api/subjects/{id}` el **id de la URL** es el que se usa; si llega `id` en el body, se **sobrescribe** con el de la URL (igual que hicimos con Students).

---

## 7) Manejo de errores
Reutiliza tu `GlobalExceptionHandler`. Si quieres distinguir *not found* para Subjects, puedes capturar `NoSuchElementException`:

```java
@ExceptionHandler(NoSuchElementException.class)
public ResponseEntity<ApiError> handleNoSuch(NoSuchElementException ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(ex.getMessage(), HttpStatus.NOT_FOUND));
}
```

---

## 8) Probar con **Thunder Client**
1. **GET all**
   - `GET http://localhost:8080/api/subjects`
2. **GET by id**
   - `GET http://localhost:8080/api/subjects/1`
3. **POST create**
   - `POST http://localhost:8080/api/subjects`
   - Headers: `Content-Type: application/json`
   - Body (JSON):
     ```json
     { "id": 99, "code": "ALG", "name": "Álgebra Lineal", "ects": 6 }
     ```
4. **PUT update**
   - `PUT http://localhost:8080/api/subjects/99`
   - Headers: `Content-Type: application/json`
   - Body (JSON):
     ```json
     { "id": 99, "code": "ALG", "name": "Álgebra Lineal (Actualizada)", "ects": 6 }
     ```
5. **DELETE**
   - `DELETE http://localhost:8080/api/subjects/99`

**Códigos esperados:** 200 (GET/PUT), 201 (POST), 204 (DELETE), 400 (validación), 404 (no existe).

---

## 9) Checklist de entrega
- [ ] `Subject.java` creado con validaciones.
- [ ] `data/subjects.json` creado y con contenido válido.
- [ ] `dis.subjects.file` configurado.
- [ ] `SubjectFileRepository`, `SubjectService`, `SubjectController` implementados.
- [ ] Endpoints probados en Thunder Client con las 5 operaciones CRUD.
- [ ] Mensajes de error **claros** (400/404) gracias al `GlobalExceptionHandler`.

---

## 10) (Opcional) Extensiones interesantes
- **Búsqueda por código**: `GET /api/subjects/search?code=DIS`.
- **PATCH parcial** para actualizar solo un campo.
- **Validación extra**: `code` en mayúsculas con una `@Pattern` (`^[A-Z0-9]{2,8}$`).

---

## 11) Preguntas frecuentes
- **¿Hace falta reiniciar al cambiar el código?** Sí, salvo que uses **DevTools** (reinicio automático tras guardar).
- **¿Debo mandar `id` en el body al hacer `PUT`?** Puedes, pero se ignora si difiere; **manda el id correcto en la URL**.
- **¿Puedo reutilizar clases de Students?** Sí: patrón y estructura son los mismos.

¡A por ello! 🚀

---

# PARTE 2: API de **Enrollments** (Matrículas) — Desarrollo Independiente

> **⚠️ ATENCIÓN:** Esta parte debes desarrollarla **TÚ SOLO**, sin código guía completo. Solo tienes las especificaciones y algunos tips. ¡Es tu momento de demostrar lo aprendido!

## Objetivos de aprendizaje
- Aplicar los patrones aprendidos en Students/Subjects a una nueva entidad.
- Implementar **relaciones** entre entidades (Student ↔ Subject).
- Añadir **lógica de negocio** más compleja.
- Desarrollar de forma **autónoma** siguiendo especificaciones.

---

## Especificaciones del modelo `Enrollment`

### Campos requeridos:
- `id` (Integer): Identificador único de la matrícula
- `studentId` (Integer): ID del estudiante matriculado
- `subjectId` (Integer): ID de la asignatura  
- `enrollmentDate` (LocalDate): Fecha de matrícula
- `grade` (Double, opcional): Nota final (0.0 - 10.0, puede ser null)
- `status` (String): Estado de la matrícula ("ACTIVE", "COMPLETED", "DROPPED")

### Validaciones requeridas:
- `id`, `studentId`, `subjectId` son obligatorios (`@NotNull`)
- `enrollmentDate` obligatoria y no puede ser futura
- `grade` si está presente debe estar entre 0.0 y 10.0
- `status` debe ser uno de los valores permitidos
- **Regla de negocio**: No puede haber matrículas duplicadas (mismo student + subject)

---

## Endpoints requeridos

```
GET    /api/enrollments              → Lista todas las matrículas
GET    /api/enrollments/{id}         → Obtiene una matrícula por ID
POST   /api/enrollments              → Crea nueva matrícula
PUT    /api/enrollments/{id}         → Actualiza matrícula
DELETE /api/enrollments/{id}         → Elimina matrícula

GET    /api/enrollments/student/{studentId}  → Matrículas de un estudiante
GET    /api/enrollments/subject/{subjectId}  → Matrículas de una asignatura
PUT    /api/enrollments/{id}/grade   → Actualiza solo la nota (body: {"grade": 8.5})
```

---

## Funcionalidades extra requeridas

### 1. Validación de existencia
- Al crear/actualizar un `Enrollment`, verificar que `studentId` y `subjectId` existen en sus respectivos repositorios.
- Si no existen, devolver error 400 con mensaje claro.

### 2. Prevención de duplicados
- No permitir matricular el mismo estudiante en la misma asignatura dos veces.
- Si ya existe, devolver error 409 (Conflict) con mensaje descriptivo.

### 3. Endpoint de estadísticas (opcional pero recomendado)
```
GET /api/enrollments/stats → {
  "totalEnrollments": 150,
  "activeEnrollments": 120,
  "completedEnrollments": 25,
  "averageGrade": 7.2
}
```

---

## Estructura de archivos a crear

```
src/main/java/com/ufv/dis/p7/
├── model/Enrollment.java
├── repository/EnrollmentFileRepository.java  
├── service/EnrollmentService.java
└── controller/EnrollmentController.java

data/enrollments.json  (crear con datos de ejemplo)
```

---

## Tips de implementación

### Datos de ejemplo para `data/enrollments.json`:
```json
[
  {
    "id": 1,
    "studentId": 1,
    "subjectId": 1, 
    "enrollmentDate": "2024-09-01",
    "grade": null,
    "status": "ACTIVE"
  },
  {
    "id": 2,
    "studentId": 1,
    "subjectId": 2,
    "enrollmentDate": "2024-09-01", 
    "grade": 8.5,
    "status": "COMPLETED"
  }
]
```

### Configuración en `application.properties`:
```properties
dis.enrollments.file=./data/enrollments.json
```

### Validaciones con Jakarta:
- `@NotNull`, `@PastOrPresent`, `@DecimalMin`, `@DecimalMax`
- `@Pattern` para validar el status
- Validación custom para prevenir duplicados (implementar en el service)

### Manejo de fechas:
- Usa `LocalDate` para `enrollmentDate`
- Jackson lo serializa automáticamente como "2024-09-01"

---

## Testing con Thunder Client

### Casos de prueba obligatorios:
1. **Crear matrícula válida** → 201
2. **Crear matrícula con student inexistente** → 400  
3. **Crear matrícula duplicada** → 409
4. **Listar matrículas de un estudiante** → 200 con array
5. **Actualizar solo la nota** → 200
6. **Obtener estadísticas** → 200 con JSON de stats

---

## Criterios de evaluación específicos

- [ ] **Modelo** `Enrollment` con todas las validaciones
- [ ] **Repository** funcional con persistencia JSON
- [ ] **Service** con lógica de negocio (validaciones de existencia y duplicados)
- [ ] **Controller** con todos los endpoints especificados
- [ ] **Manejo de errores** apropiado (400, 404, 409)
- [ ] **Endpoints extra** (by student, by subject, update grade)
- [ ] **Datos de prueba** funcionando correctamente

---

## 🚨 Importante
- **NO hay código de referencia completo** para esta parte
- Debes **adaptar** los patrones de Students/Subjects
- **Piensa** en las validaciones de negocio necesarias
- **Prueba** exhaustivamente con Thunder Client
- **Organiza** tu código siguiendo las mismas convenciones

## 💡 ¿Atascado?
1. Revisa cómo está implementado `StudentFileRepository` 
2. Observa el patrón del `StudentController`
3. Analiza las validaciones del modelo `Student`
4. Reutiliza el `GlobalExceptionHandler` existente

---

**¡Es tu momento de brillar como desarrollador!** 🌟

---

# EVIDENCIAS: Capturas de Thunder Client (2.0/10)

## 📸 Requisitos de Evidencias

Para obtener la **máxima calificación (10/10)**, debes incluir **capturas de pantalla** que demuestren el funcionamiento de tu API con **Thunder Client** en Visual Studio Code.

### Capturas Requeridas

Debes subir **5 capturas específicas** a la carpeta `evidencias/` con estos nombres **EXACTOS** (case sensitive):

1. **`ThunderClient_GET_Students.png`** o **`.jpg`**
   - Captura de `GET /api/students` mostrando lista de estudiantes
   - Debe verse la URL, el método GET, y la respuesta JSON con array de estudiantes

2. **`ThunderClient_POST_Students.png`** o **`.jpg`**
   - Captura de `POST /api/students` creando un nuevo estudiante
   - Debe verse el body JSON en Thunder Client y respuesta 201 Created

3. **`ThunderClient_GET_Subjects.png`** o **`.jpg`**
   - Captura de `GET /api/subjects` mostrando lista de asignaturas
   - Debe verse la respuesta JSON con array de subjects

4. **`ThunderClient_POST_Enrollments.png`** o **`.jpg`**
   - Captura de `POST /api/enrollments` creando una nueva matrícula
   - Debe verse el body JSON y respuesta 201 Created

5. **`ThunderClient_GET_Enrollments_Student.png`** o **`.jpg`**
   - Captura de `GET /api/enrollments/student/{id}` mostrando matrículas de un estudiante
   - Debe verse la URL con ID específico y respuesta JSON

### 📋 Checklist de Evidencias

- [ ] Las 5 capturas están en la carpeta `evidencias/`
- [ ] Los nombres son **exactamente** los especificados (case sensitive)
- [ ] Formato `.png` o `.jpg`
- [ ] Se ve claramente **Thunder Client** en **Visual Studio Code**
- [ ] Cada captura muestra la **URL**, **método HTTP**, y **respuesta**
- [ ] Las respuestas muestran **datos reales** de tu API funcionando

### ⚠️ Importante

- **Nombres incorrectos = 0 puntos** en evidencias
- Las capturas deben mostrar **tu API funcionando realmente**
- Se revisarán manualmente para verificar autenticidad
- Deben tomarse en **Visual Studio Code** con **Thunder Client**

### 💡 Tips para las Capturas

1. **Asegúrate** de que se vea la interfaz completa de Thunder Client
2. **Incluye** tanto la petición (URL, método, body) como la respuesta
3. **Usa datos realistas** en tus pruebas
4. **Verifica** que los códigos de estado sean correctos (200, 201, etc.)
5. **Guarda** las capturas con la **resolución adecuada** (legibles)

---

**¡Las evidencias son clave para demostrar que tu API funciona correctamente!** 📋✅

