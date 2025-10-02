# P07 Notes - REST Microservice with Spring Boot

## Table of Contents
1. [Introduction to REST Microservices](#1-introduction-to-rest-microservices)
2. [Spring Boot Fundamentals](#2-spring-boot-fundamentals)
3. [Maven and Dependency Management](#3-maven-and-dependency-management)
4. [Layered Architecture](#4-layered-architecture)
5. [Spring Annotations](#5-spring-annotations)
6. [REST API and HTTP Methods](#6-rest-api-and-http-methods)
7. [JSON Handling with Jackson](#7-json-handling-with-jackson)
8. [Data Validation](#8-data-validation)
9. [Exception Handling](#9-exception-handling)
10. [Dependency Injection](#10-dependency-injection)
11. [Configuration with Properties](#11-configuration-with-properties)
12. [File Persistence](#12-file-persistence)
13. [REST API Testing](#13-rest-api-testing)

---

## 1. Introduction to REST Microservices

### What is a Microservice?
A **microservice** is a software architecture where an application is divided into small independent services that communicate with each other. Each microservice:
- Is **autonomous** and independently deployable
- Has a **specific responsibility**
- Communicates through **well-defined APIs**
- Can use different technologies and databases

### REST (Representational State Transfer)
REST is an architectural style for web services that uses:
- **Resources** identified by URLs (e.g., `/api/students`)
- **Standard HTTP methods** (GET, POST, PUT, DELETE)
- **JSON format** for data exchange
- **Stateless** (no state between requests)

### Advantages of REST Microservices
- **Scalability**: Each service scales independently
- **Maintainability**: Smaller and easier to maintain code
- **Flexibility**: Different technologies per service
- **Independent deployment**: Updates without affecting other services

---

## 2. Spring Boot Fundamentals

### What is Spring Boot?
Spring Boot is a framework that simplifies Spring application development:
- **Automatic configuration** (autoconfiguration)
- **Embedded server** (Tomcat included)
- **Pre-configured starter dependencies**
- **Production ready** with metrics and health checks

### Basic Structure
```java
@SpringBootApplication
public class StudentsApplication {
    public static void main(String[] args) {
        SpringApplication.run(StudentsApplication.class, args);
    }
}
```

The `@SpringBootApplication` annotation combines:
- `@Configuration`: Marks the class as a configuration source
- `@EnableAutoConfiguration`: Enables automatic configuration
- `@ComponentScan`: Scans components in current package and subpackages

### Key Principles
- **Convention over Configuration**: Configuration by convention
- **Opinionated defaults**: Smart default values
- **Standalone**: Independent application with embedded server

---

## 3. Maven and Dependency Management

### What is Maven?
Maven is a build automation and project management tool for Java:
- **Automatic dependency management**
- **Standardized build lifecycle**
- **Central repository** of libraries
- **Declarative configuration** in `pom.xml`

### POM.xml Structure
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    
    <!-- Project identification -->
    <groupId>com.ufv.dis</groupId>
    <artifactId>p7-students-microservice</artifactId>
    <version>1.0.0</version>
    
    <!-- Properties -->
    <properties>
        <java.version>21</java.version>
        <spring.boot.version>3.3.2</spring.boot.version>
    </properties>
</project>
```

### Spring Boot Dependencies Used

#### spring-boot-starter-web
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
```
**Includes:**
- Spring MVC for REST APIs
- Embedded Tomcat
- Jackson for JSON
- Web validation

#### spring-boot-starter-validation
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```
**Provides:**
- Hibernate Validator
- Jakarta Bean Validation API
- Validation annotations (@NotNull, @Email, etc.)

### Essential Maven Commands
```bash
mvn clean compile      # Compile the project
mvn package            # Create executable JAR
mvn spring-boot:run    # Run the application
mvn test              # Run tests
```

---

## 4. Layered Architecture

### MVC Pattern (Model-View-Controller)
In Spring Boot REST, we follow a layered architecture:

```
┌─────────────────┐
│   Controller    │ ← REST API endpoints
├─────────────────┤
│    Service      │ ← Business logic
├─────────────────┤
│   Repository    │ ← Data access
├─────────────────┤
│     Model       │ ← Entities/DTOs
└─────────────────┘
```

### Responsibilities of Each Layer

#### Controller
- **Responsibility**: Handle HTTP requests
- **Functions**: 
  - Receive requests
  - Validate input
  - Call service
  - Return response

```java
@RestController
@RequestMapping("/api/students")
public class StudentController {
    // REST endpoints
}
```

#### Service
- **Responsibility**: Business logic
- **Functions**:
  - Process data
  - Apply business rules
  - Coordinate operations
  - Transactionality

```java
@Service
public class StudentService {
    // Business logic
}
```

#### Repository
- **Responsibility**: Data access
- **Functions**:
  - CRUD operations
  - Persistence
  - Storage abstraction

```java
@Repository
public class StudentFileRepository {
    // Persistence operations
}
```

#### Model
- **Responsibility**: Represent data
- **Functions**:
  - Domain entities
  - DTOs (Data Transfer Objects)
  - Data validations

```java
public class Student {
    // Properties and validations
}
```

---

## 5. Spring Annotations

### Stereotype Annotations

#### @Component
Marks a class as a Spring-managed component:
```java
@Component
public class MyComponent {
    // Generic component
}
```

#### @Service
Specialization of @Component for service layer:
```java
@Service
public class StudentService {
    // Business logic
}
```

#### @Repository
Specialization of @Component for data access layer:
```java
@Repository
public class StudentRepository {
    // Data access
}
```

#### @Controller vs @RestController
```java
@Controller  // Returns views (HTML)
public class WebController { }

@RestController  // Returns data (JSON)
public class ApiController { }
```

### Configuration Annotations

#### @Configuration
Marks a class as configuration source:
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
Injects configuration values:
```java
@Value("${dis.students.file:./data/students.json}")
private String filePath;
```

### Lifecycle Annotations

#### @PostConstruct
Executes method after construction:
```java
@PostConstruct
public void init() {
    // Initialization
}
```

---

## 6. REST API and HTTP Methods

### HTTP Methods and Their Purpose

| Method   | Purpose                  | Idempotent | Body |
|----------|--------------------------|------------|------|
| `GET`    | Read/Retrieve data      | ✅          | ❌   |
| `POST`   | Create new resources    | ❌          | ✅   |
| `PUT`    | Update completely       | ✅          | ✅   |
| `PATCH`  | Update partially        | ❌          | ✅   |
| `DELETE` | Delete resources        | ✅          | ❌   |

### HTTP Status Codes

#### 2xx - Success
- `200 OK`: Successful operation
- `201 Created`: Resource created successfully
- `204 No Content`: Successful operation with no content

#### 4xx - Client Error
- `400 Bad Request`: Invalid data
- `404 Not Found`: Resource not found
- `409 Conflict`: Conflict (e.g., duplicate ID)

#### 5xx - Server Error
- `500 Internal Server Error`: Internal error

### Mapping Annotations

#### @RequestMapping
Generic URL mapping:
```java
@RequestMapping("/api/students")
public class StudentController { }
```

#### Specific Mappings
```java
@GetMapping                     // GET
@PostMapping                    // POST
@PutMapping("/{id}")           // PUT
@DeleteMapping("/{id}")        // DELETE
```

#### @PathVariable
Extracts values from URL:
```java
@GetMapping("/{id}")
public Student getById(@PathVariable("id") int id) {
    return service.getById(id);
}
```

#### @RequestBody
Converts JSON from body to Java object:
```java
@PostMapping
public Student create(@RequestBody Student student) {
    return service.create(student);
}
```

### Complete Controller Example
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

## 7. JSON Handling with Jackson

### What is Jackson?
Jackson is the default library in Spring Boot for:
- **Serialization**: Java Object → JSON
- **Deserialization**: JSON → Java Object

### Automatic Conversions

#### Serialization (Object → JSON)
```java
Student student = new Student(1, "Alice", "alice@example.com");
// Jackson automatically converts to:
{
    "id": 1,
    "name": "Alice",
    "email": "alice@example.com"
}
```

#### Deserialization (JSON → Object)
```java
// JSON received in POST:
{
    "id": 2,
    "name": "Bob",
    "email": "bob@example.com"
}
// Jackson automatically converts to Student object
```

### ObjectMapper
For manual JSON handling:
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

### Configuration in Spring Boot
Jackson is configured automatically, but can be customized:
```properties
# application.properties
spring.jackson.date-format=yyyy-MM-dd
spring.jackson.serialization.indent-output=true
```

---

## 8. Data Validation

### Jakarta Bean Validation
Standard framework for validating data in Java:

#### Main Annotations

##### @NotNull
Validates that field is not null:
```java
@NotNull
private Integer id;
```

##### @NotBlank
Validates that string is not null, empty, or whitespace only:
```java
@NotBlank
private String name;
```

##### @Email
Validates email format:
```java
@Email
@NotBlank
private String email;
```

##### @Min and @Max
Validates numeric ranges:
```java
@Min(1)
@Max(30)
private int ects;
```

##### @Pattern
Validates regular expressions:
```java
@Pattern(regexp = "^[A-Z0-9]{2,8}$", message = "Code must be 2-8 uppercase alphanumeric characters")
private String code;
```

### Model Example with Validations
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

### Validation Activation
In controllers, use `@Valid`:
```java
@PostMapping
public ResponseEntity<Student> create(@Valid @RequestBody Student student) {
    // If validation fails, MethodArgumentNotValidException is thrown
    Student created = service.create(student);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
}
```

### Custom Validation Messages
```java
@NotBlank(message = "Name is required")
private String name;

@Email(message = "Invalid email format")
private String email;
```

---

## 9. Exception Handling

### @ControllerAdvice
Global exception handling across the entire application:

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

### ApiError Class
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

### Custom Exceptions
```java
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
```

### Usage in Controllers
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

## 10. Dependency Injection

### What is Dependency Injection?
A pattern where objects receive their dependencies from outside rather than creating them internally.

### Types of Injection

#### Constructor Injection (Recommended)
```java
@Service
public class StudentService {
    private final StudentRepository repository;
    
    // Spring automatically injects the dependency
    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }
}
```

#### Field Injection (Not recommended)
```java
@Service
public class StudentService {
    @Autowired
    private StudentRepository repository;  // Less testable
}
```

### Advantages of Constructor Injection
- **Immutability**: Final fields
- **Testability**: Easy to mock dependencies
- **Validation**: Fails fast if dependencies are missing
- **Thread-safe**: Immutable objects

### @Autowired vs Constructor
```java
// Automatic if only one constructor
public StudentService(StudentRepository repository) {
    this.repository = repository;
}

// Explicit if multiple constructors
@Autowired
public StudentService(StudentRepository repository, EmailService emailService) {
    this.repository = repository;
    this.emailService = emailService;
}
```

### Dependency Resolution
Spring resolves dependencies by:
1. **Type** (most common)
2. **Name** of the bean
3. **@Qualifier** to disambiguate

---

## 11. Configuration with Properties

### application.properties
Main Spring Boot configuration file:

```properties
# Server configuration
server.port=8080
server.servlet.context-path=/api

# Custom configuration
dis.students.file=./data/students.json
dis.subjects.file=./data/subjects.json

# Logging configuration
logging.level.com.ufv.dis.p7=DEBUG
logging.level.org.springframework.web=INFO
```

### @Value for Property Injection
```java
@Repository
public class StudentFileRepository {
    
    @Value("${dis.students.file:./data/students.json}")
    private String filePath;  // Default value if property doesn't exist
    
    // ...
}
```

### @ConfigurationProperties (Alternative)
For complex configurations:
```java
@ConfigurationProperties(prefix = "dis")
@Component
public class DisProperties {
    private String studentsFile;
    private String subjectsFile;
    
    // getters and setters
}
```

### Profiles
Different configurations per environment:
```properties
# application-dev.properties
server.port=8081
logging.level.root=DEBUG

# application-prod.properties
server.port=8080
logging.level.root=WARN
```

Activate profile:
```bash
java -jar app.jar --spring.profiles.active=dev
```

---

## 12. File Persistence

### Repository Pattern
Abstracts data access:
```java
@Repository
public class StudentFileRepository {
    
    private final ObjectMapper mapper = new ObjectMapper();
    private final Map<Integer, Student> data = new ConcurrentHashMap<>();
    
    @Value("${dis.students.file:./data/students.json}")
    private String filePath;
}
```

### Initialization with @PostConstruct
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

### Automatic Persistence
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
    student.setId(id);  // URL id takes precedence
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
- **ConcurrentHashMap**: Thread-safe map
- **synchronized**: Synchronized methods for init/persist
- **Atomic operations**: Atomic operations

---

## 13. REST API Testing

### Thunder Client (Recommended for students)
VS Code extension for API testing:

#### Setup
1. Install "Thunder Client" extension
2. Create new request
3. Configure method, URL, headers, body

#### Request Examples

##### GET - List all
```
Method: GET
URL: http://localhost:8080/api/students
Headers: (none needed)
Body: (empty)
Expected: 200 OK + JSON array
```

##### POST - Create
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
Expected: 201 Created + created object
```

##### PUT - Update
```
Method: PUT
URL: http://localhost:8080/api/students/99
Headers: Content-Type: application/json
Body:
{
    "name": "Updated Student",
    "email": "updated@example.com"
}
Expected: 200 OK + updated object
```

##### DELETE - Delete
```
Method: DELETE
URL: http://localhost:8080/api/students/99
Headers: (none needed)
Body: (empty)
Expected: 204 No Content
```

### Important Test Cases

#### Validations
```json
// POST with invalid data
{
    "name": "",           // Should fail: NotBlank
    "email": "invalid"    // Should fail: Email format
}
// Expected: 400 Bad Request
```

#### Resource Not Found
```
GET http://localhost:8080/api/students/99999
Expected: 404 Not Found
```

#### Duplicate IDs
```json
// POST with existing ID
{
    "id": 1,              // ID already exists
    "name": "Duplicate",
    "email": "dup@test.com"
}
// Expected: 400 Bad Request
```

### cURL (Alternative)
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

## Advanced Concepts (Optional)

### ResponseEntity
Granular control of HTTP responses:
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
To allow requests from different domains:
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

## Summary and Best Practices

### Development Checklist
- [ ] Clear layered structure (Controller → Service → Repository)
- [ ] Model validations with Jakarta Validation
- [ ] Exception handling with @ControllerAdvice
- [ ] Constructor dependency injection
- [ ] Externalized configuration with @Value
- [ ] Appropriate logging
- [ ] Complete testing with Thunder Client

### Common Mistakes to Avoid
1. **Not validating input data**
2. **Mixing business logic in controllers**
3. **Not handling exceptions appropriately**
4. **Using field injection instead of constructor**
5. **Not synchronizing file access**
6. **Forgetting correct HTTP status codes**

### Final Project Structure
```
src/main/java/com/ufv/dis/p7/
├── StudentsApplication.java        # Main class
├── api/
│   ├── ApiError.java              # Error class
│   ├── GlobalExceptionHandler.java # Global exception handling
│   └── NotFoundException.java      # Custom exception
├── controller/
│   ├── StudentController.java     # Students REST API
│   └── SubjectController.java     # Subjects REST API
├── model/
│   ├── Student.java              # Student entity
│   └── Subject.java              # Subject entity
├── repository/
│   ├── StudentFileRepository.java # Students persistence
│   └── SubjectFileRepository.java # Subjects persistence
└── service/
    ├── StudentService.java       # Students business logic
    └── SubjectService.java       # Subjects business logic
```

This document covers all the theoretical concepts necessary to understand and successfully complete the P07 practice of REST microservices with Spring Boot.