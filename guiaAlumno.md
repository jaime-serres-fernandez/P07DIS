# P7 · Ampliación: API de **Subjects** (Asignaturas) — Guía para el Alumno

## ¿Qué vas a aprender?
- Diseñar y exponer **nuevos endpoints REST** para un recurso distinto a `Students`: **`Subjects`**.
- Aplicar el patrón **model → repository → service → controller**.
- **Persistir** asignaturas en un archivo **JSON** (`data/subjects.json`) reutilizando lo aprendido en P5.
- Probar la API con **Thunder Client** o `curl`.
- Entender buenas prácticas de **validación** y **manejo de errores**.

---

## 0) Requisitos y punto de partida
- Proyecto de la **P7** funcionando (endpoints de `Students` OK).
- **Java 21**, **Maven**, VSCode con extensiones de Java y **Thunder Client**.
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
            String json = Files.readString(f.toPath());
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
