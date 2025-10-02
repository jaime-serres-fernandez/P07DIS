# Apuntes P07 - Microservicio REST con Spring Boot

## Índice
1. [Introducción a los Microservicios REST](#1-introducción-a-los-microservicios-rest)
2. [Spring Boot Fundamentals](#2-spring-boot-fundamentals)
3. [Maven y Gestión de Dependencias](#3-maven-y-gestión-de-dependencias)
4. [Arquitectura en Capas](#4-arquitectura-en-capas)
5. [Anotaciones Spring](#5-anotaciones-spring)
6. [API REST y Métodos HTTP](#6-api-rest-y-métodos-http)
7. [Manejo de JSON con Jackson](#7-manejo-de-json-con-jackson)
8. [Validación de Datos](#8-validación-de-datos)
9. [Manejo de Excepciones](#9-manejo-de-excepciones)
10. [Inyección de Dependencias](#10-inyección-de-dependencias)
11. [Configuración con Properties](#11-configuración-con-properties)
12. [Persistencia en Archivos](#12-persistencia-en-archivos)
13. [Testing de APIs REST](#13-testing-de-apis-rest)

---

## 1. Introducción a los Microservicios REST

### ¿Qué es un Microservicio?
Un **microservicio** es una arquitectura de software donde una aplicación se divide en pequeños servicios independientes que se comunican entre sí. Cada microservicio:
- Es **autónomo** y desplegable independientemente
- Tiene una **responsabilidad específica**
- Se comunica a través de **APIs bien definidas**
- Puede usar diferentes tecnologías y bases de datos

### REST (Representational State Transfer)
REST es un estilo arquitectónico para servicios web que utiliza:
- **Recursos** identificados por URLs (ej: `/api/students`)
- **Métodos HTTP** estándar (GET, POST, PUT, DELETE)
- **Formato JSON** para intercambio de datos
- **Stateless** (sin estado entre peticiones)

### Ventajas de los Microservicios REST
- **Escalabilidad**: Cada servicio se escala independientemente
- **Mantenibilidad**: Código más pequeño y fácil de mantener
- **Flexibilidad**: Diferentes tecnologías por servicio
- **Despliegue independiente**: Actualizaciones sin afectar otros servicios

---

## 2. Spring Boot Fundamentals

### ¿Qué es Spring Boot?
Spring Boot es un framework que simplifica el desarrollo de aplicaciones Spring:
- **Configuración automática** (autoconfiguration)
- **Servidor embebido** (Tomcat incluido)
- **Dependencias starter** preconfiguradas
- **Producción lista** con métricas y health checks

### Estructura Básica
```java
@SpringBootApplication
public class StudentsApplication {
    public static void main(String[] args) {
        SpringApplication.run(StudentsApplication.class, args);
    }
}
```

La anotación `@SpringBootApplication` combina:
- `@Configuration`: Marca la clase como fuente de configuración
- `@EnableAutoConfiguration`: Habilita la configuración automática
- `@ComponentScan`: Escanea componentes en el paquete actual y subpaquetes

### Principios Clave
- **Convention over Configuration**: Configuración por convención
- **Opinionated defaults**: Valores por defecto inteligentes
- **Standalone**: Aplicación independiente con servidor embebido

---

## 3. Maven y Gestión de Dependencias

### ¿Qué es Maven?
Maven es una herramienta de construcción y gestión de proyectos Java:
- **Gestión de dependencias** automática
- **Ciclo de vida** estandarizado de construcción
- **Repositorio central** de librerías
- **Configuración declarativa** en `pom.xml`

### Estructura del POM.xml
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    
    <!-- Identificación del proyecto -->
    <groupId>com.ufv.dis</groupId>
    <artifactId>p7-students-microservice</artifactId>
    <version>1.0.0</version>
    
    <!-- Propiedades -->
    <properties>
        <java.version>21</java.version>
        <spring.boot.version>3.3.2</spring.boot.version>
    </properties>
</project>
```

### Dependencias Spring Boot Utilizadas

#### spring-boot-starter-web
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
```
**Incluye:**
- Spring MVC para APIs REST
- Tomcat embebido
- Jackson para JSON
- Validación web

#### spring-boot-starter-validation
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```
**Proporciona:**
- Hibernate Validator
- Jakarta Bean Validation API
- Anotaciones de validación (@NotNull, @Email, etc.)

### Comandos Maven Esenciales
```bash
mvn clean compile      # Compilar el proyecto
mvn package            # Crear JAR ejecutable
mvn spring-boot:run    # Ejecutar la aplicación
mvn test              # Ejecutar tests
```

---

## 4. Arquitectura en Capas

### Patrón MVC (Model-View-Controller)
En Spring Boot REST, seguimos una arquitectura en capas:

```
┌─────────────────┐
│   Controller    │ ← API REST endpoints
├─────────────────┤
│    Service      │ ← Lógica de negocio
├─────────────────┤
│   Repository    │ ← Acceso a datos
├─────────────────┤
│     Model       │ ← Entidades/DTOs
└─────────────────┘
```

### Responsabilidades de Cada Capa

#### Controller (Controlador)
- **Responsabilidad**: Manejar peticiones HTTP
- **Funciones**: 
  - Recibir requests
  - Validar entrada
  - Llamar al service
  - Retornar response

```java
@RestController
@RequestMapping("/api/students")
public class StudentController {
    // Endpoints REST
}
```

#### Service (Servicio)
- **Responsabilidad**: Lógica de negocio
- **Funciones**:
  - Procesar datos
  - Aplicar reglas de negocio
  - Coordinar operaciones
  - Transaccionalidad

```java
@Service
public class StudentService {
    // Lógica de negocio
}
```

#### Repository (Repositorio)
- **Responsabilidad**: Acceso a datos
- **Funciones**:
  - CRUD operations
  - Persistencia
  - Abstracción de almacenamiento

```java
@Repository
public class StudentFileRepository {
    // Operaciones de persistencia
}
```

#### Model (Modelo)
- **Responsabilidad**: Representar datos
- **Funciones**:
  - Entidades de dominio
  - DTOs (Data Transfer Objects)
  - Validaciones de datos

```java
public class Student {
    // Propiedades y validaciones
}
```

---

## 5. Anotaciones Spring

### Anotaciones de Estereotipo

#### @Component
Marca una clase como componente Spring gestionado:
```java
@Component
public class MyComponent {
    // Componente genérico
}
```

#### @Service
Especialización de @Component para la capa de servicio:
```java
@Service
public class StudentService {
    // Lógica de negocio
}
```

#### @Repository
Especialización de @Component para la capa de acceso a datos:
```java
@Repository
public class StudentRepository {
    // Acceso a datos
}
```

#### @Controller vs @RestController
```java
@Controller  // Retorna vistas (HTML)
public class WebController { }

@RestController  // Retorna datos (JSON)
public class ApiController { }
```

### Anotaciones de Configuración

#### @Configuration
Marca una clase como fuente de configuración:
```java
@Configuration
public class AppConfig {
    @Bean
    public MyService myService() {
        return new MyService();
    }
}
```

#### @Value
Inyecta valores de configuración:
```java
@Value("${dis.students.file:./data/students.json}")
private String filePath;
```

### Anotaciones del Ciclo de Vida

#### @PostConstruct
Ejecuta método después de la construcción:
```java
@PostConstruct
public void init() {
    // Inicialización
}
```

---

## 6. API REST y Métodos HTTP

### Métodos HTTP y su Propósito

| Método   | Propósito                | Idempotente | Body |
|----------|--------------------------|-------------|------|
| `GET`    | Leer/Obtener datos      | ✅          | ❌   |
| `POST`   | Crear nuevos recursos   | ❌          | ✅   |
| `PUT`    | Actualizar completamente| ✅          | ✅   |
| `PATCH`  | Actualizar parcialmente | ❌          | ✅   |
| `DELETE` | Eliminar recursos       | ✅          | ❌   |

### Códigos de Estado HTTP

#### 2xx - Éxito
- `200 OK`: Operación exitosa
- `201 Created`: Recurso creado exitosamente
- `204 No Content`: Operación exitosa sin contenido

#### 4xx - Error del Cliente
- `400 Bad Request`: Datos inválidos
- `404 Not Found`: Recurso no encontrado
- `409 Conflict`: Conflicto (ej: ID duplicado)

#### 5xx - Error del Servidor
- `500 Internal Server Error`: Error interno

### Anotaciones de Mapeo

#### @RequestMapping
Mapeo genérico de URLs:
```java
@RequestMapping("/api/students")
public class StudentController { }
```

#### Mapeos Específicos
```java
@GetMapping                     // GET
@PostMapping                    // POST
@PutMapping("/{id}")           // PUT
@DeleteMapping("/{id}")        // DELETE
```

#### @PathVariable
Extrae valores de la URL:
```java
@GetMapping("/{id}")
public Student getById(@PathVariable("id") int id) {
    return service.getById(id);
}
```

#### @RequestBody
Convierte JSON del body a objeto Java:
```java
@PostMapping
public Student create(@RequestBody Student student) {
    return service.create(student);
}
```

### Ejemplo Completo de Controller
```java
@RestController
@RequestMapping("/api/students")
public class StudentController {
    
    private final StudentService service;
    
    public StudentController(StudentService service) {
        this.service = service;
    }
    
    @GetMapping
    public List<Student> getAll() {
        return service.getAll();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Student> getById(@PathVariable int id) {
        Student student = service.getById(id);
        return student != null ? 
            ResponseEntity.ok(student) : 
            ResponseEntity.notFound().build();
    }
    
    @PostMapping
    public ResponseEntity<Student> create(@Valid @RequestBody Student student) {
        Student created = service.create(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public Student update(@PathVariable int id, @Valid @RequestBody Student student) {
        return service.update(id, student);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
```

---

## 7. Manejo de JSON con Jackson

### ¿Qué es Jackson?
Jackson es la librería por defecto en Spring Boot para:
- **Serialización**: Java Object → JSON
- **Deserialización**: JSON → Java Object

### Conversiones Automáticas

#### Serialización (Object → JSON)
```java
Student student = new Student(1, "Alice", "alice@example.com");
// Jackson automáticamente convierte a:
{
    "id": 1,
    "name": "Alice",
    "email": "alice@example.com"
}
```

#### Deserialización (JSON → Object)
```java
// JSON recibido en POST:
{
    "id": 2,
    "name": "Bob",
    "email": "bob@example.com"
}
// Jackson automáticamente convierte a objeto Student
```

### ObjectMapper
Para manejo manual de JSON:
```java
private final ObjectMapper mapper = new ObjectMapper();

// Object to JSON
String json = mapper.writeValueAsString(student);

// JSON to Object
Student student = mapper.readValue(json, Student.class);

// JSON to List
List<Student> students = mapper.readValue(json, 
    new TypeReference<List<Student>>(){});
```

### Configuración en Spring Boot
Jackson se configura automáticamente, pero se puede personalizar:
```properties
# application.properties
spring.jackson.date-format=yyyy-MM-dd
spring.jackson.serialization.indent-output=true
```

---

## 8. Validación de Datos

### Jakarta Bean Validation
Framework estándar para validar datos en Java:

#### Anotaciones Principales

##### @NotNull
Valida que el campo no sea null:
```java
@NotNull
private Integer id;
```

##### @NotBlank
Valida que string no sea null, vacío o solo espacios:
```java
@NotBlank
private String name;
```

##### @Email
Valida formato de email:
```java
@Email
@NotBlank
private String email;
```

##### @Min y @Max
Valida rangos numéricos:
```java
@Min(1)
@Max(30)
private int ects;
```

##### @Pattern
Valida expresiones regulares:
```java
@Pattern(regexp = "^[A-Z0-9]{2,8}$", message = "Code must be 2-8 uppercase alphanumeric characters")
private String code;
```

### Ejemplo de Modelo con Validaciones
```java
public class Student {
    @NotNull(message = "ID is required")
    private Integer id;
    
    @NotBlank(message = "Name cannot be empty")
    private String name;
    
    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    private String email;
    
    // constructors, getters, setters...
}
```

### Activación de Validación
En controllers, usar `@Valid`:
```java
@PostMapping
public ResponseEntity<Student> create(@Valid @RequestBody Student student) {
    // Si validación falla, se lanza MethodArgumentNotValidException
    Student created = service.create(student);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
}
```

### Mensajes de Validación Personalizados
```java
@NotBlank(message = "El nombre es obligatorio")
private String name;

@Email(message = "Formato de email inválido")
private String email;
```

---

## 9. Manejo de Excepciones

### @ControllerAdvice
Manejo global de excepciones en toda la aplicación:

```java
@ControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        
        ApiError apiError = new ApiError(message, HttpStatus.BAD_REQUEST);
        return ResponseEntity.badRequest().body(apiError);
    }
    
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(NotFoundException ex) {
        ApiError apiError = new ApiError(ex.getMessage(), HttpStatus.NOT_FOUND);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
    }
    
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException ex) {
        ApiError apiError = new ApiError(ex.getMessage(), HttpStatus.BAD_REQUEST);
        return ResponseEntity.badRequest().body(apiError);
    }
}
```

### Clase ApiError
```java
public class ApiError {
    private String message;
    private int status;
    
    public ApiError(String message, HttpStatus status) {
        this.message = message;
        this.status = status.value();
    }
    
    // getters
}
```

### Excepciones Personalizadas
```java
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
```

### Uso en Controllers
```java
@GetMapping("/{id}")
public ResponseEntity<Student> getById(@PathVariable int id) {
    Student student = service.getById(id);
    if (student == null) {
        throw new NotFoundException("Student with id " + id + " not found");
    }
    return ResponseEntity.ok(student);
}
```

---

## 10. Inyección de Dependencias

### ¿Qué es la Inyección de Dependencias?
Patrón donde los objetos reciben sus dependencias desde el exterior en lugar de crearlas internamente.

### Tipos de Inyección

#### Constructor Injection (Recomendada)
```java
@Service
public class StudentService {
    private final StudentRepository repository;
    
    // Spring inyecta automáticamente la dependencia
    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }
}
```

#### Field Injection (No recomendada)
```java
@Service
public class StudentService {
    @Autowired
    private StudentRepository repository;  // Menos testeable
}
```

### Ventajas de Constructor Injection
- **Inmutabilidad**: Campos final
- **Testabilidad**: Fácil mockear dependencias
- **Validación**: Falla rápido si faltan dependencias
- **Thread-safe**: Objetos inmutables

### @Autowired vs Constructor
```java
// Automático si solo hay un constructor
public StudentService(StudentRepository repository) {
    this.repository = repository;
}

// Explícito si hay múltiples constructores
@Autowired
public StudentService(StudentRepository repository, EmailService emailService) {
    this.repository = repository;
    this.emailService = emailService;
}
```

### Resolución de Dependencias
Spring resuelve dependencias por:
1. **Tipo** (más común)
2. **Nombre** del bean
3. **@Qualifier** para desambiguar

---

## 11. Configuración con Properties

### application.properties
Archivo principal de configuración de Spring Boot:

```properties
# Configuración del servidor
server.port=8080
server.servlet.context-path=/api

# Configuración personalizada
dis.students.file=./data/students.json
dis.subjects.file=./data/subjects.json

# Configuración de logging
logging.level.com.ufv.dis.p7=DEBUG
logging.level.org.springframework.web=INFO
```

### @Value para Inyectar Propiedades
```java
@Repository
public class StudentFileRepository {
    
    @Value("${dis.students.file:./data/students.json}")
    private String filePath;  // Valor por defecto si no existe la propiedad
    
    // ...
}
```

### @ConfigurationProperties (Alternativa)
Para configuraciones complejas:
```java
@ConfigurationProperties(prefix = "dis")
@Component
public class DisProperties {
    private String studentsFile;
    private String subjectsFile;
    
    // getters y setters
}
```

### Profiles
Diferentes configuraciones por entorno:
```properties
# application-dev.properties
server.port=8081
logging.level.root=DEBUG

# application-prod.properties
server.port=8080
logging.level.root=WARN
```

Activar profile:
```bash
java -jar app.jar --spring.profiles.active=dev
```

---

## 12. Persistencia en Archivos

### Patrón Repository
Abstrae el acceso a datos:
```java
@Repository
public class StudentFileRepository {
    
    private final ObjectMapper mapper = new ObjectMapper();
    private final Map<Integer, Student> data = new ConcurrentHashMap<>();
    
    @Value("${dis.students.file:./data/students.json}")
    private String filePath;
}
```

### Inicialización con @PostConstruct
```java
@PostConstruct
private synchronized void init() {
    try {
        File file = new File(filePath);
        if (!file.exists()) {
            file.getParentFile().mkdirs();
            mapper.writeValue(file, new ArrayList<Student>());
        }
        
        String json = new String(Files.readAllBytes(file.toPath()));
        List<Student> students = mapper.readValue(json, 
            new TypeReference<List<Student>>(){});
            
        data.clear();
        for (Student student : students) {
            data.put(student.getId(), student);
        }
    } catch (IOException e) {
        throw new RuntimeException("Cannot load students file", e);
    }
}
```

### Persistencia Automática
```java
private synchronized void persist() {
    try {
        File file = new File(filePath);
        mapper.writerWithDefaultPrettyPrinter()
              .writeValue(file, new ArrayList<>(data.values()));
    } catch (IOException e) {
        throw new RuntimeException("Cannot persist students file", e);
    }
}
```

### CRUD Operations
```java
public List<Student> findAll() {
    return new ArrayList<>(data.values());
}

public Optional<Student> findById(int id) {
    return Optional.ofNullable(data.get(id));
}

public Student create(Student student) {
    if (data.containsKey(student.getId())) {
        throw new IllegalArgumentException("Student already exists");
    }
    data.put(student.getId(), student);
    persist();
    return student;
}

public Student update(int id, Student student) {
    if (!data.containsKey(id)) {
        throw new NotFoundException("Student not found");
    }
    student.setId(id);  // El ID de la URL manda
    data.put(id, student);
    persist();
    return student;
}

public void delete(int id) {
    if (!data.containsKey(id)) {
        throw new NotFoundException("Student not found");
    }
    data.remove(id);
    persist();
}
```

### Thread Safety
- **ConcurrentHashMap**: Mapa thread-safe
- **synchronized**: Métodos sincronizados para init/persist
- **Atomic operations**: Operaciones atómicas

---

## 13. Testing de APIs REST

### Thunder Client (Recomendado para estudiantes)
Extension de VS Code para testing de APIs:

#### Configuración
1. Instalar extensión "Thunder Client"
2. Crear nueva request
3. Configurar método, URL, headers, body

#### Ejemplos de Requests

##### GET - Listar todos
```
Method: GET
URL: http://localhost:8080/api/students
Headers: (ninguno necesario)
Body: (vacío)
Expected: 200 OK + JSON array
```

##### POST - Crear
```
Method: POST
URL: http://localhost:8080/api/students
Headers: Content-Type: application/json
Body: 
{
    "id": 99,
    "name": "Test Student",
    "email": "test@example.com"
}
Expected: 201 Created + objeto creado
```

##### PUT - Actualizar
```
Method: PUT
URL: http://localhost:8080/api/students/99
Headers: Content-Type: application/json
Body:
{
    "name": "Updated Student",
    "email": "updated@example.com"
}
Expected: 200 OK + objeto actualizado
```

##### DELETE - Eliminar
```
Method: DELETE
URL: http://localhost:8080/api/students/99
Headers: (ninguno necesario)
Body: (vacío)
Expected: 204 No Content
```

### Casos de Prueba Importantes

#### Validaciones
```json
// POST con datos inválidos
{
    "name": "",           // Debe fallar: NotBlank
    "email": "invalid"    // Debe fallar: Email format
}
// Expected: 400 Bad Request
```

#### Recursos No Encontrados
```
GET http://localhost:8080/api/students/99999
Expected: 404 Not Found
```

#### IDs Duplicados
```json
// POST con ID existente
{
    "id": 1,              // ID ya existe
    "name": "Duplicate",
    "email": "dup@test.com"
}
// Expected: 400 Bad Request
```

### cURL (Alternativa)
```bash
# GET all
curl -X GET http://localhost:8080/api/students

# POST create
curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{"id":99,"name":"Test","email":"test@example.com"}'

# PUT update
curl -X PUT http://localhost:8080/api/students/99 \
  -H "Content-Type: application/json" \
  -d '{"name":"Updated","email":"updated@example.com"}'

# DELETE
curl -X DELETE http://localhost:8080/api/students/99
```

---

## Conceptos Avanzados (Opcionales)

### ResponseEntity
Control granular de respuestas HTTP:
```java
@GetMapping("/{id}")
public ResponseEntity<Student> getById(@PathVariable int id) {
    Student student = service.getById(id);
    
    if (student == null) {
        return ResponseEntity.notFound().build();
    }
    
    return ResponseEntity.ok()
            .header("X-Student-Id", String.valueOf(id))
            .body(student);
}
```

### CORS (Cross-Origin Resource Sharing)
Para permitir requests desde diferentes dominios:
```java
@CrossOrigin(origins = "http://localhost:3000")
@RestController
public class StudentController {
    // ...
}
```

### Logging
```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
public class StudentController {
    private static final Logger log = LoggerFactory.getLogger(StudentController.class);
    
    @GetMapping
    public List<Student> getAll() {
        log.info("Getting all students");
        return service.getAll();
    }
}
```

---

## Resumen y Mejores Prácticas

### Checklist de Desarrollo
- [ ] Estructura de capas clara (Controller → Service → Repository)
- [ ] Validaciones en modelos con Jakarta Validation
- [ ] Manejo de excepciones con @ControllerAdvice
- [ ] Inyección de dependencias por constructor
- [ ] Configuración externalizada con @Value
- [ ] Logging apropiado
- [ ] Testing completo con Thunder Client

### Errores Comunes a Evitar
1. **No validar datos de entrada**
2. **Mezclar lógica de negocio en controllers**
3. **No manejar excepciones apropiadamente**
4. **Usar field injection en lugar de constructor**
5. **No sincronizar acceso a archivos**
6. **Olvidar códigos de estado HTTP correctos**

### Estructura Final del Proyecto
```
src/main/java/com/ufv/dis/p7/
├── StudentsApplication.java        # Clase principal
├── api/
│   ├── ApiError.java              # Clase para errores
│   ├── GlobalExceptionHandler.java # Manejo global de excepciones
│   └── NotFoundException.java      # Excepción personalizada
├── controller/
│   ├── StudentController.java     # API REST Students
│   └── SubjectController.java     # API REST Subjects
├── model/
│   ├── Student.java              # Entidad Student
│   └── Subject.java              # Entidad Subject
├── repository/
│   ├── StudentFileRepository.java # Persistencia Students
│   └── SubjectFileRepository.java # Persistencia Subjects
└── service/
    ├── StudentService.java       # Lógica de negocio Students
    └── SubjectService.java       # Lógica de negocio Subjects
```

