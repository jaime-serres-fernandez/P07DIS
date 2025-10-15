# Arquitectura en Capas: Controller, Service, Repository y Model

---

## 🎯 Introducción

Hasta ahora habéis visto programación orientada a objetos, estructuras de datos y algunos patrones de diseño. Ahora es momento de dar el siguiente paso: **organizar el código de manera profesional**.

La arquitectura en capas no es solo "hacer carpetas bonitas", es una **metodología fundamental** que se usa en el 99% de las aplicaciones empresariales. Desde Netflix hasta tu banco, todos usan esta estructura.

---

## �️ La metáfora del restaurante

Imagina que trabajas en un restaurante de alta cocina. No mezclas las funciones: el camarero no cocina y el chef no sirve mesas, ¿verdad? Cada área tiene su responsabilidad específica:

```
┌─────────────────────────────────┐
│        CONTROLLER               │ ← �️ Camarero (atiende clientes)
│     "Interfaz HTTP"             │    Toma pedidos y sirve platos
├─────────────────────────────────┤
│         SERVICE                 │ ← 👨‍🍳 Chef (procesa pedidos)
│     "Lógica de negocio"         │    Decide cómo preparar cada plato
├─────────────────────────────────┤
│       REPOSITORY                │ ← 🥫 Despensa (almacena ingredientes)
│     "Acceso a datos"            │    Guarda y busca ingredientes
├─────────────────────────────────┤
│         MODEL                   │ ← 📋 Recetas (define ingredientes)
│   "Estructura de datos"         │    Especifica qué lleva cada plato
└─────────────────────────────────┘
```

**Regla de oro:** Cada área tiene su función específica y se comunica solo con las áreas necesarias. El camarero no va directamente a la despensa, primero consulta al chef.

### 🍽️ ¿Cómo funciona nuestro "restaurante de software"?

- **🍽️ CAMARERO (Controller)**: Recibe el pedido del cliente, lo anota correctamente y lo pasa al chef. Al final, sirve el plato preparado.
- **👨‍🍳 CHEF (Service)**: Recibe el pedido, decide cómo prepararlo según las reglas del restaurante, y coordina qué ingredientes necesita de la despensa.
- **🥫 DESPENSA (Repository)**: Almacena todos los ingredientes de forma organizada. Sabe exactamente dónde está cada cosa y cómo conservarla.
- **📋 RECETAS (Model)**: Define exactamente qué ingredientes lleva cada plato y en qué cantidades. Es la "estructura" de cada comida.

---

## 📋 1. MODEL - Los cimientos de todo

### ¿Qué es?
El **Model** define la estructura de tus datos. Son las "plantillas" que describen cómo son los objetos de tu aplicación.

### ¿Por qué es importante?
- Es lo **más estable** de tu aplicación
- Define el "vocabulario" común que usan todas las capas
- Contiene las **validaciones básicas** de los datos

### Ejemplo práctico: Student.java
```java
package com.ufv.dis.p7.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class Student {
    @NotNull                    // ← Validación: el ID es obligatorio
    private Integer id;

    @NotBlank                   // ← Validación: el nombre no puede estar vacío
    private String name;

    @Email                      // ← Validación: debe ser un email válido
    @NotBlank
    private String email;

    // Constructores
    public Student() {}
    
    public Student(Integer id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    // Getters y Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
```

### 🔍 Puntos clave del Model:
1. **Solo datos y validaciones básicas** (no lógica compleja)
2. **Inmutable cuando sea posible** (usa final si puedes)
3. **Anotaciones de validación** para garantizar integridad
4. **Sin dependencias** de otras capas

---

## 🗄️ 2. REPOSITORY - El almacén de datos

### ¿Qué es?
El **Repository** es responsable de **guardar, buscar, actualizar y eliminar** datos. Es tu "biblioteca personal" que sabe dónde está cada cosa.

### ¿Por qué separarlo?
- **Flexibilidad**: Hoy usas archivos JSON, mañana PostgreSQL
- **Abstracción**: El resto de la aplicación no sabe CÓMO se guardan los datos
- **Testabilidad**: Puedes usar datos falsos en tests

### Ejemplo práctico: StudentFileRepository.java
```java
package com.ufv.dis.p7.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufv.dis.p7.model.Student;
import org.springframework.stereotype.Repository;

@Repository  // ← Spring sabe que esta clase maneja datos
public class StudentFileRepository {
    
    private final ObjectMapper mapper = new ObjectMapper();
    private final Map<Integer, Student> data = new ConcurrentHashMap<>();
    
    @Value("${dis.students.file:./data/students.json}")
    private String filePath;

    // Inicializa cargando datos del archivo
    @PostConstruct
    public void init() {
        // Lee el archivo JSON y carga los datos en memoria
    }

    // CRUD Operations (Create, Read, Update, Delete)
    
    public List<Student> findAll() {
        return new ArrayList<>(data.values());
    }
    
    public Optional<Student> findById(int id) {
        return Optional.ofNullable(data.get(id));
    }
    
    public Student create(Student student) {
        int nextId = data.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
        student.setId(nextId);
        data.put(nextId, student);
        persist(); // Guarda en archivo
        return student;
    }
    
    public Student update(int id, Student student) {
        if (!data.containsKey(id)) {
            throw new NotFoundException("Student not found");
        }
        student.setId(id);
        data.put(id, student);
        persist(); // Guarda en archivo
        return student;
    }
    
    public void delete(int id) {
        data.remove(id);
        persist(); // Guarda en archivo
    }

    // Método privado para persistir cambios
    private void persist() {
        // Escribe los datos al archivo JSON
    }
}
```

### 🔍 Puntos clave del Repository:
1. **Solo operaciones CRUD** (Create, Read, Update, Delete)
2. **Abstrae el almacenamiento** (archivo, BD, memoria, etc.)
3. **Maneja la persistencia** de forma transparente
4. **Sin lógica de negocio** (eso va en Service)

---

## 🧠 3. SERVICE - La lógica de negocio

### ¿Qué es?
El **Service** contiene las **reglas de tu aplicación** y coordina las operaciones. Es el "cerebro" que toma decisiones.

### ¿Por qué separarlo?
- **Reutilización**: La misma lógica sirve para web, móvil, consola...
- **Testabilidad**: Puedes probar la lógica sin HTTP ni base de datos
- **Mantenibilidad**: Las reglas de negocio están en un solo lugar

### Ejemplo práctico: StudentService.java
```java
package com.ufv.dis.p7.service;

import com.ufv.dis.p7.model.Student;
import com.ufv.dis.p7.repository.StudentFileRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service  // ← Spring sabe que esta clase contiene lógica de negocio
public class StudentService {
    
    private final StudentFileRepository repository;

    // Inyección de dependencias por constructor (recomendado)
    public StudentService(StudentFileRepository repository) {
        this.repository = repository;
    }

    // Operaciones de negocio
    
    public List<Student> getAll() {
        return repository.findAll();
    }

    public Student getById(int id) {
        return repository.findById(id).orElse(null);
    }

    public Student create(Student student) {
        // Aquí podrías añadir validaciones de negocio:
        // - Verificar que el email no existe
        // - Aplicar reglas específicas
        // - Enviar notificaciones
        
        validateUniqueEmail(student.getEmail());
        return repository.create(student);
    }

    public Student update(int id, Student student) {
        // Validaciones antes de actualizar
        Student existing = repository.findById(id).orElse(null);
        if (existing == null) {
            throw new NotFoundException("Student not found");
        }
        
        // Solo valida email único si ha cambiado
        if (!existing.getEmail().equals(student.getEmail())) {
            validateUniqueEmail(student.getEmail());
        }
        
        return repository.update(id, student);
    }

    public void delete(int id) {
        // Podrías validar si el estudiante está matriculado
        // antes de permitir el borrado
        repository.delete(id);
    }

    // Métodos privados para lógica de negocio
    private void validateUniqueEmail(String email) {
        boolean emailExists = repository.findAll().stream()
            .anyMatch(s -> s.getEmail().equalsIgnoreCase(email));
        
        if (emailExists) {
            throw new IllegalArgumentException("Email already exists");
        }
    }
}
```

### 🔍 Puntos clave del Service:
1. **Contiene la lógica de negocio** (reglas específicas de tu dominio)
2. **Coordina entre capas** (no accede directamente a datos)
3. **Maneja transacciones** y operaciones complejas
4. **Reutilizable** desde cualquier interfaz (web, consola, etc.)

---

## 🌐 4. CONTROLLER - La interfaz HTTP

### ¿Qué es?
El **Controller** maneja las peticiones HTTP y devuelve respuestas. Es la "recepcionista" que atiende a los visitantes (clientes).

### ¿Por qué separarlo?
- **Separación de responsabilidades**: HTTP es solo UNA forma de comunicarse
- **Flexibilidad**: Puedes tener controllers REST, GraphQL, consola...
- **Testabilidad**: Puedes probar HTTP por separado de la lógica

### Ejemplo práctico: StudentController.java
```java
package com.ufv.dis.p7.controller;

import com.ufv.dis.p7.api.NotFoundException;
import com.ufv.dis.p7.model.Student;
import com.ufv.dis.p7.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController                    // ← Combina @Controller + @ResponseBody
@RequestMapping("/api/students")   // ← Prefijo para todas las rutas
public class StudentController {

    private final StudentService service;

    // Inyección por constructor
    public StudentController(StudentService service) {
        this.service = service;
    }

    // GET /api/students - Listar todos
    @GetMapping
    public List<Student> getAll() {
        return service.getAll();
    }

    // GET /api/students/{id} - Obtener uno por ID
    @GetMapping("/{id}")
    public ResponseEntity<Student> getById(@PathVariable("id") int id) {
        Student student = service.getById(id);
        if (student == null) {
            throw new NotFoundException("Student with id " + id + " not found");
        }
        return ResponseEntity.ok(student);  // ← HTTP 200 + JSON
    }

    // POST /api/students - Crear nuevo
    @PostMapping
    public ResponseEntity<Student> create(@Valid @RequestBody Student student) {
        Student created = service.create(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);  // ← HTTP 201
    }

    // PUT /api/students/{id} - Actualizar existente
    @PutMapping("/{id}")
    public ResponseEntity<Student> update(
            @PathVariable("id") int id, 
            @Valid @RequestBody Student student) {
        Student updated = service.update(id, student);
        return ResponseEntity.ok(updated);  // ← HTTP 200
    }

    // DELETE /api/students/{id} - Eliminar
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();  // ← HTTP 204
    }
}
```

### 🔍 Puntos clave del Controller:
1. **Solo maneja HTTP** (request/response, códigos de estado)
2. **Validación de entrada** (@Valid, @PathVariable, @RequestBody)
3. **Conversión JSON** (automática con Spring)
4. **Sin lógica de negocio** (delega todo al Service)

---

## 🔄 Flujo completo de una petición

Vamos a seguir paso a paso qué pasa cuando un cliente hace `GET /api/students/1` (como si fuera un pedido en nuestro restaurante):

```
🍽️ Cliente                                   🏪 Restaurante Spring Boot
   │
   │ "Quiero el estudiante número 1"
   └─────────────────────────────────────────────────────────────┐
                                                                 │
   ┌─────────────────────────────────────────────────────────────┘
   │
   ▼ 1. 🍽️ CAMARERO recibe el pedido
   ┌─────────────────────────────────────────┐
   │  StudentController.getById(1)           │
   │  - Anota el pedido (extrae ID)          │
   │  - Se lo pasa al chef                   │
   └─────────────────┬───────────────────────┘
                     │
                     ▼ 2. 👨‍🍳 CHEF procesa el pedido
   ┌─────────────────────────────────────────┐
   │  StudentService.getById(1)              │
   │  - Revisa si puede servir el plato      │
   │  - Decide qué ingredientes necesita     │
   │  - Pide ingredientes a la despensa      │
   └─────────────────┬───────────────────────┘
                     │
                     ▼ 3. 🥫 DESPENSA busca los ingredientes
   ┌─────────────────────────────────────────┐
   │  StudentFileRepository.findById(1)      │
   │  - Busca en el almacén (archivo JSON)   │
   │  - Encuentra los datos del estudiante   │
   │  - Entrega los "ingredientes" al chef   │
   └─────────────────┬───────────────────────┘
                     │
                     ▼ 4. 📋 DESPENSA entrega según RECETA
   ┌─────────────────────────────────────────┐
   │  Student(id=1, name="Juan",             │
   │          email="juan@ufv.es")           │
   │  Datos estructurados según el Model     │
   └─────────────────┬───────────────────────┘
                     │
                     ▼ 5. 👨‍🍳 CHEF prepara el "plato"
   ┌─────────────────────────────────────────┐
   │  StudentService procesa y retorna       │
   │  - Aplica reglas del restaurante        │
   │  - Prepara la "presentación" final      │
   │  - Entrega el plato al camarero         │
   └─────────────────┬───────────────────────┘
                     │
                     ▼ 6. 🍽️ CAMARERO sirve al cliente
   ┌─────────────────────────────────────────┐
   │  ResponseEntity.ok(student)             │
   │  - Presenta el plato bonito (JSON)      │
   │  - Con todos los complementos (headers) │
   │  - Entrega al cliente con una sonrisa   │
   └─────────────────┬───────────────────────┘
                     │
   ┌─────────────────┘
   │ "Aquí tiene su estudiante": {"id":1,"name":"Juan","email":"juan@ufv.es"}
   ▼
🍽️ Cliente disfruta su "plato de datos"
```

---

## 🎯 ¿Por qué es tan importante esta separación?

### 1. 🎯 **Principio de Responsabilidad Única (SRP)**
Cada clase tiene **una sola razón para cambiar**:

| Si necesitas cambiar... | Solo tocas... | Ejemplo |
|------------------------|---------------|---------|
| La base de datos | Repository | De archivos JSON a PostgreSQL |
| Las reglas de negocio | Service | "Los estudiantes menores de 16 no pueden matricularse" |
| La interfaz HTTP | Controller | De REST a GraphQL |
| La estructura de datos | Model | Añadir campo "fecha_nacimiento" |

### 2. 🧪 **Testabilidad extrema**
Puedes probar cada capa por separado:

```java
// Test del Service SIN base de datos NI HTTP
@Test
void testCreateStudent() {
    // Arrange: Mock del repository
    StudentFileRepository mockRepo = mock(StudentFileRepository.class);
    when(mockRepo.create(any(Student.class))).thenReturn(student);
    
    StudentService service = new StudentService(mockRepo);
    
    // Act: Ejecutar la lógica
    Student result = service.create(student);
    
    // Assert: Verificar el resultado
    assertThat(result).isNotNull();
    assertThat(result.getName()).isEqualTo("Juan");
}
```

### 3. 🔄 **Reutilización máxima**
Tu `StudentService` puede ser usado por:
- ✅ Controller REST (para aplicación web)
- ✅ Controller GraphQL (para aplicación móvil)
- ✅ Scheduled Task (para procesos automáticos)
- ✅ Command Line Interface (para administración)

### 4. 🛠️ **Mantenibilidad a largo plazo**
Con 50.000 líneas de código:
- 🐛 **Bug en validación** → Busca en Service
- 🐛 **Bug en persistencia** → Busca en Repository  
- 🐛 **Bug en HTTP** → Busca en Controller
- 🐛 **Bug en estructura** → Busca en Model

---

## 📈 Beneficios en el mundo real

### 🏢 **En la empresa**
- **Equipos especializados**: Frontend toca Controllers, Backend toca Services
- **Depliegues independientes**: Cambias Repository sin afectar Controllers
- **Escalabilidad**: Cada capa puede escalarse por separado

### 👨‍💻 **Para el desarrollador**
- **Código más limpio**: Cada archivo tiene un propósito claro
- **Debugging más fácil**: Sabes exactamente dónde buscar
- **Onboarding rápido**: Los nuevos desarrolladores entienden la estructura

### 🚀 **Para el proyecto**
- **Menos bugs**: Separación clara evita efectos secundarios
- **Más velocidad**: Desarrollas features sin romper lo existente
- **Mejor calidad**: Cada capa se puede optimizar independientemente

---

## ⚠️ Errores comunes que debes evitar

### ❌ **Controller con lógica de negocio**
```java
// MAL - Controller con validaciones complejas
@PostMapping
public ResponseEntity<Student> create(@RequestBody Student student) {
    // ❌ Lógica de negocio en Controller
    if (studentRepository.findByEmail(student.getEmail()).isPresent()) {
        return ResponseEntity.badRequest().build();
    }
    return ResponseEntity.ok(studentRepository.save(student));
}
```

```java
// BIEN - Controller delegando al Service
@PostMapping
public ResponseEntity<Student> create(@RequestBody Student student) {
    Student created = studentService.create(student);  // ✅ Delega al Service
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
}
```

### ❌ **Service accediendo directamente a HTTP**
```java
// MAL - Service conociendo detalles HTTP
@Service
public class StudentService {
    public ResponseEntity<Student> createStudent(HttpServletRequest request) {
        // ❌ Service no debería conocer HTTP
    }
}
```

```java
// BIEN - Service trabajando con objetos del dominio
@Service
public class StudentService {
    public Student create(Student student) {  // ✅ Solo objetos del dominio
        validateUniqueEmail(student.getEmail());
        return repository.create(student);
    }
}
```

### ❌ **Repository con lógica de negocio**
```java
// MAL - Repository validando reglas de negocio
@Repository
public class StudentRepository {
    public Student save(Student student) {
        // ❌ Validación de negocio en Repository
        if (student.getAge() < 16) {
            throw new IllegalArgumentException("Too young");
        }
        return doSave(student);
    }
}
```

```java
// BIEN - Repository solo persiste
@Repository
public class StudentRepository {
    public Student save(Student student) {  // ✅ Solo persistencia
        return doSave(student);
    }
}
```

---

## 🎓 Ejercicios para practicar

### 📝 **Ejercicio 1: Identifica la capa**
Para cada funcionalidad, indica en qué capa debería ir:

1. Validar que un email tiene formato correcto → **Model** (validación básica)
2. Verificar que un estudiante no está duplicado → **Service** (regla de negocio)
3. Guardar un estudiante en archivo JSON → **Repository** (persistencia)
4. Recibir una petición POST → **Controller** (HTTP)
5. Calcular la edad de un estudiante → **Service** (lógica de negocio)

### 📝 **Ejercicio 2: Refactoriza este código malo**
```java
// Código con arquitectura mezclada - ¡Arréglalo!
@RestController
public class BadStudentController {
    
    @PostMapping("/students")
    public String createStudent(@RequestBody String json) throws IOException {
        // Parsing manual del JSON
        ObjectMapper mapper = new ObjectMapper();
        Student student = mapper.readValue(json, Student.class);
        
        // Validación en Controller (MAL)
        if (student.getName() == null || student.getName().trim().isEmpty()) {
            return "Error: Name is required";
        }
        
        // Acceso directo a archivo (MAL)
        File file = new File("students.json");
        List<Student> students = mapper.readValue(file, new TypeReference<List<Student>>(){});
        
        // Lógica de negocio en Controller (MAL)
        for (Student s : students) {
            if (s.getEmail().equals(student.getEmail())) {
                return "Error: Email already exists";
            }
        }
        
        // Más persistencia en Controller (MAL)
        student.setId(students.size() + 1);
        students.add(student);
        mapper.writeValue(file, students);
        
        return "Student created successfully";
    }
}
```

**Solución:** Crear las 4 capas separadas y mover cada responsabilidad a su lugar correspondiente.

---

## 🔗 Siguientes pasos

Una vez que domines esta arquitectura básica, los siguientes conceptos serán:

1. **DTOs (Data Transfer Objects)** - Para separar modelos internos de externos
2. **Mappers** - Para convertir entre DTOs y Entities
3. **Specifications** - Para queries complejas
4. **Transactions** - Para operaciones atómicas
5. **Security** - Para autenticación y autorización
6. **Caching** - Para optimizar performance

---

## 🎉 Conclusión

La arquitectura en capas no es solo una "buena práctica", es **fundamental** para:
- ✅ Escribir código mantenible y escalable
- ✅ Trabajar en equipo de forma eficiente  
- ✅ Adaptarse a cambios tecnológicos
- ✅ Conseguir trabajo en la industria

**Recuerda:** Cada vez que escribas código, pregúntate:
- ¿Esta responsabilidad está en la capa correcta?
- ¿Puedo cambiar una capa sin afectar las otras?
- ¿Puedo testear esta funcionalidad por separado?

Si la respuesta es **SÍ**, vas por buen camino. Si es **NO**, refactoriza hasta que lo sea.

---

*💡 **Tip final:** Esta arquitectura la verás en Spring Boot, .NET Core, Django, Express.js... Es **universal** en el desarrollo de software. ¡Domínala y tendrás una base sólida para cualquier tecnología!*