# Layered Architecture: Controller, Service, Repository and Model

## 📚 Guide for 3rd year Computer Engineering students

---

## 🎯 Introduction

As 3rd year students, you've already covered object-oriented programming, data structures, and some design patterns. Now it's time to take the next step: **organizing code professionally**.

Layered architecture isn't just about "making pretty folders" - it's a **fundamental methodology** used in 99% of enterprise applications. From Netflix to your bank, everyone uses this structure.

---

## �️ The restaurant metaphor

Imagine you work in a high-end restaurant. You don't mix functions: the waiter doesn't cook and the chef doesn't serve tables, right? Each area has its specific responsibility:

```
┌─────────────────────────────────┐
│        CONTROLLER               │ ← �️ Waiter (serves customers)
│      "HTTP Interface"           │    Takes orders and serves dishes
├─────────────────────────────────┤
│         SERVICE                 │ ← 👨‍🍳 Chef (processes orders)
│      "Business Logic"           │    Decides how to prepare each dish
├─────────────────────────────────┤
│       REPOSITORY                │ ← 🥫 Pantry (stores ingredients)
│       "Data Access"             │    Stores and finds ingredients
├─────────────────────────────────┤
│         MODEL                   │ ← 📋 Recipes (defines ingredients)
│      "Data Structure"           │    Specifies what goes in each dish
└─────────────────────────────────┘
```

**Golden rule:** Each area has its specific function and communicates only with the necessary areas. The waiter doesn't go directly to the pantry, first consults the chef.

### 🍽️ How does our "software restaurant" work?

- **🍽️ WAITER (Controller)**: Receives the customer's order, writes it down correctly, and passes it to the chef. Finally, serves the prepared dish.
- **👨‍🍳 CHEF (Service)**: Receives the order, decides how to prepare it according to restaurant rules, and coordinates what ingredients are needed from the pantry.
- **🥫 PANTRY (Repository)**: Stores all ingredients in an organized way. Knows exactly where everything is and how to preserve it.
- **📋 RECIPES (Model)**: Defines exactly what ingredients each dish contains and in what quantities. It's the "structure" of each meal.

---

## 📋 1. MODEL - The foundation of everything

### What is it?
The **Model** defines the structure of your data. They are the "templates" that describe what the objects in your application look like.

### Why is it important?
- It's the **most stable** part of your application
- Defines the common "vocabulary" used by all layers
- Contains **basic data validations**

### Practical example: Student.java
```java
package com.ufv.dis.p7.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class Student {
    @NotNull                    // ← Validation: ID is mandatory
    private Integer id;

    @NotBlank                   // ← Validation: name cannot be empty
    private String name;

    @Email                      // ← Validation: must be a valid email
    @NotBlank
    private String email;

    // Constructors
    public Student() {}
    
    public Student(Integer id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
```

### 🔍 Model key points:
1. **Only data and basic validations** (no complex logic)
2. **Immutable when possible** (use final if you can)
3. **Validation annotations** to ensure integrity
4. **No dependencies** on other layers

---

## 🗄️ 2. REPOSITORY - The data warehouse

### What is it?
The **Repository** is responsible for **saving, searching, updating and deleting** data. It's your "personal library" that knows where everything is.

### Why separate it?
- **Flexibility**: Today you use JSON files, tomorrow PostgreSQL
- **Abstraction**: The rest of the application doesn't know HOW data is stored
- **Testability**: You can use fake data in tests

### Practical example: StudentFileRepository.java
```java
package com.ufv.dis.p7.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufv.dis.p7.model.Student;
import org.springframework.stereotype.Repository;

@Repository  // ← Spring knows this class handles data
public class StudentFileRepository {
    
    private final ObjectMapper mapper = new ObjectMapper();
    private final Map<Integer, Student> data = new ConcurrentHashMap<>();
    
    @Value("${dis.students.file:./data/students.json}")
    private String filePath;

    // Initialize by loading data from file
    @PostConstruct
    public void init() {
        // Read JSON file and load data into memory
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
        persist(); // Save to file
        return student;
    }
    
    public Student update(int id, Student student) {
        if (!data.containsKey(id)) {
            throw new NotFoundException("Student not found");
        }
        student.setId(id);
        data.put(id, student);
        persist(); // Save to file
        return student;
    }
    
    public void delete(int id) {
        data.remove(id);
        persist(); // Save to file
    }

    // Private method to persist changes
    private void persist() {
        // Write data to JSON file
    }
}
```

### 🔍 Repository key points:
1. **Only CRUD operations** (Create, Read, Update, Delete)
2. **Abstracts storage** (file, DB, memory, etc.)
3. **Handles persistence** transparently
4. **No business logic** (that goes in Service)

---

## 🧠 3. SERVICE - The business logic

### What is it?
The **Service** contains your **application rules** and coordinates operations. It's the "brain" that makes decisions.

### Why separate it?
- **Reusability**: The same logic works for web, mobile, console...
- **Testability**: You can test logic without HTTP or database
- **Maintainability**: Business rules are in one place

### Practical example: StudentService.java
```java
package com.ufv.dis.p7.service;

import com.ufv.dis.p7.model.Student;
import com.ufv.dis.p7.repository.StudentFileRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service  // ← Spring knows this class contains business logic
public class StudentService {
    
    private final StudentFileRepository repository;

    // Constructor dependency injection (recommended)
    public StudentService(StudentFileRepository repository) {
        this.repository = repository;
    }

    // Business operations
    
    public List<Student> getAll() {
        return repository.findAll();
    }

    public Student getById(int id) {
        return repository.findById(id).orElse(null);
    }

    public Student create(Student student) {
        // Here you could add business validations:
        // - Verify email doesn't exist
        // - Apply specific rules
        // - Send notifications
        
        validateUniqueEmail(student.getEmail());
        return repository.create(student);
    }

    public Student update(int id, Student student) {
        // Validations before updating
        Student existing = repository.findById(id).orElse(null);
        if (existing == null) {
            throw new NotFoundException("Student not found");
        }
        
        // Only validate unique email if it has changed
        if (!existing.getEmail().equals(student.getEmail())) {
            validateUniqueEmail(student.getEmail());
        }
        
        return repository.update(id, student);
    }

    public void delete(int id) {
        // You could validate if student is enrolled
        // before allowing deletion
        repository.delete(id);
    }

    // Private methods for business logic
    private void validateUniqueEmail(String email) {
        boolean emailExists = repository.findAll().stream()
            .anyMatch(s -> s.getEmail().equalsIgnoreCase(email));
        
        if (emailExists) {
            throw new IllegalArgumentException("Email already exists");
        }
    }
}
```

### 🔍 Service key points:
1. **Contains business logic** (domain-specific rules)
2. **Coordinates between layers** (doesn't access data directly)
3. **Handles transactions** and complex operations
4. **Reusable** from any interface (web, console, etc.)

---

## 🌐 4. CONTROLLER - The HTTP interface

### What is it?
The **Controller** handles HTTP requests and returns responses. It's the "receptionist" that serves visitors (clients).

### Why separate it?
- **Separation of concerns**: HTTP is just ONE way to communicate
- **Flexibility**: You can have REST, GraphQL, console controllers...
- **Testability**: You can test HTTP separately from logic

### Practical example: StudentController.java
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

@RestController                    // ← Combines @Controller + @ResponseBody
@RequestMapping("/api/students")   // ← Prefix for all routes
public class StudentController {

    private final StudentService service;

    // Constructor injection
    public StudentController(StudentService service) {
        this.service = service;
    }

    // GET /api/students - List all
    @GetMapping
    public List<Student> getAll() {
        return service.getAll();
    }

    // GET /api/students/{id} - Get one by ID
    @GetMapping("/{id}")
    public ResponseEntity<Student> getById(@PathVariable("id") int id) {
        Student student = service.getById(id);
        if (student == null) {
            throw new NotFoundException("Student with id " + id + " not found");
        }
        return ResponseEntity.ok(student);  // ← HTTP 200 + JSON
    }

    // POST /api/students - Create new
    @PostMapping
    public ResponseEntity<Student> create(@Valid @RequestBody Student student) {
        Student created = service.create(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);  // ← HTTP 201
    }

    // PUT /api/students/{id} - Update existing
    @PutMapping("/{id}")
    public ResponseEntity<Student> update(
            @PathVariable("id") int id, 
            @Valid @RequestBody Student student) {
        Student updated = service.update(id, student);
        return ResponseEntity.ok(updated);  // ← HTTP 200
    }

    // DELETE /api/students/{id} - Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();  // ← HTTP 204
    }
}
```

### 🔍 Controller key points:
1. **Only handles HTTP** (request/response, status codes)
2. **Input validation** (@Valid, @PathVariable, @RequestBody)
3. **JSON conversion** (automatic with Spring)
4. **No business logic** (delegates everything to Service)

---

## 🔄 Complete request flow

Let's follow step by step what happens when a client makes `GET /api/students/1` (like an order in our restaurant):

```
🍽️ Customer                                  🏪 Spring Boot Restaurant
   │
   │ "I want student number 1"
   └─────────────────────────────────────────────────────────────┐
                                                                 │
   ┌─────────────────────────────────────────────────────────────┘
   │
   ▼ 1. 🍽️ WAITER takes the order
   ┌─────────────────────────────────────────┐
   │  StudentController.getById(1)           │
   │  - Writes down the order (extracts ID)  │
   │  - Passes it to the chef                │
   └─────────────────┬───────────────────────┘
                     │
                     ▼ 2. 👨‍🍳 CHEF processes the order
   ┌─────────────────────────────────────────┐
   │  StudentService.getById(1)              │
   │  - Checks if the dish can be served     │
   │  - Decides what ingredients are needed  │
   │  - Requests ingredients from pantry     │
   └─────────────────┬───────────────────────┘
                     │
                     ▼ 3. 🥫 PANTRY searches for ingredients
   ┌─────────────────────────────────────────┐
   │  StudentFileRepository.findById(1)      │
   │  - Searches in storage (JSON file)      │
   │  - Finds the student data               │
   │  - Delivers the "ingredients" to chef   │
   └─────────────────┬───────────────────────┘
                     │
                     ▼ 4. 📋 PANTRY delivers according to RECIPE
   ┌─────────────────────────────────────────┐
   │  Student(id=1, name="John",             │
   │          email="john@ufv.es")           │
   │  Data structured according to Model     │
   └─────────────────┬───────────────────────┘
                     │
                     ▼ 5. 👨‍🍳 CHEF prepares the "dish"
   ┌─────────────────────────────────────────┐
   │  StudentService processes and returns   │
   │  - Applies restaurant rules             │
   │  - Prepares the final "presentation"    │
   │  - Delivers the dish to the waiter      │
   └─────────────────┬───────────────────────┘
                     │
                     ▼ 6. 🍽️ WAITER serves the customer
   ┌─────────────────────────────────────────┐
   │  ResponseEntity.ok(student)             │
   │  - Presents the dish nicely (JSON)      │
   │  - With all accompaniments (headers)    │
   │  - Delivers to customer with a smile    │
   └─────────────────┬───────────────────────┘
                     │
   ┌─────────────────┘
   │ "Here's your student": {"id":1,"name":"John","email":"john@ufv.es"}
   ▼
🍽️ Customer enjoys their "data dish"
```

---

## 🎯 Why is this separation so important?

### 1. 🎯 **Single Responsibility Principle (SRP)**
Each class has **only one reason to change**:

| If you need to change... | You only touch... | Example |
|-------------------------|------------------|---------|
| The database | Repository | From JSON files to PostgreSQL |
| Business rules | Service | "Students under 16 cannot enroll" |
| HTTP interface | Controller | From REST to GraphQL |
| Data structure | Model | Add "birth_date" field |

### 2. 🧪 **Extreme testability**
You can test each layer separately:

```java
// Test Service WITHOUT database OR HTTP
@Test
void testCreateStudent() {
    // Arrange: Mock the repository
    StudentFileRepository mockRepo = mock(StudentFileRepository.class);
    when(mockRepo.create(any(Student.class))).thenReturn(student);
    
    StudentService service = new StudentService(mockRepo);
    
    // Act: Execute the logic
    Student result = service.create(student);
    
    // Assert: Verify the result
    assertThat(result).isNotNull();
    assertThat(result.getName()).isEqualTo("John");
}
```

### 3. 🔄 **Maximum reusability**
Your `StudentService` can be used by:
- ✅ REST Controller (for web application)
- ✅ GraphQL Controller (for mobile application)
- ✅ Scheduled Task (for automatic processes)
- ✅ Command Line Interface (for administration)

### 4. 🛠️ **Long-term maintainability**
With 50,000 lines of code:
- 🐛 **Validation bug** → Look in Service
- 🐛 **Persistence bug** → Look in Repository  
- 🐛 **HTTP bug** → Look in Controller
- 🐛 **Structure bug** → Look in Model

---

## 📈 Real-world benefits

### 🏢 **In the company**
- **Specialized teams**: Frontend touches Controllers, Backend touches Services
- **Independent deployments**: Change Repository without affecting Controllers
- **Scalability**: Each layer can be scaled separately

### 👨‍💻 **For the developer**
- **Cleaner code**: Each file has a clear purpose
- **Easier debugging**: You know exactly where to look
- **Fast onboarding**: New developers understand the structure

### 🚀 **For the project**
- **Fewer bugs**: Clear separation avoids side effects
- **More speed**: Develop features without breaking existing code
- **Better quality**: Each layer can be optimized independently

---

## ⚠️ Common mistakes to avoid

### ❌ **Controller with business logic**
```java
// BAD - Controller with complex validations
@PostMapping
public ResponseEntity<Student> create(@RequestBody Student student) {
    // ❌ Business logic in Controller
    if (studentRepository.findByEmail(student.getEmail()).isPresent()) {
        return ResponseEntity.badRequest().build();
    }
    return ResponseEntity.ok(studentRepository.save(student));
}
```

```java
// GOOD - Controller delegating to Service
@PostMapping
public ResponseEntity<Student> create(@RequestBody Student student) {
    Student created = studentService.create(student);  // ✅ Delegates to Service
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
}
```

### ❌ **Service accessing HTTP directly**
```java
// BAD - Service knowing HTTP details
@Service
public class StudentService {
    public ResponseEntity<Student> createStudent(HttpServletRequest request) {
        // ❌ Service shouldn't know about HTTP
    }
}
```

```java
// GOOD - Service working with domain objects
@Service
public class StudentService {
    public Student create(Student student) {  // ✅ Only domain objects
        validateUniqueEmail(student.getEmail());
        return repository.create(student);
    }
}
```

### ❌ **Repository with business logic**
```java
// BAD - Repository validating business rules
@Repository
public class StudentRepository {
    public Student save(Student student) {
        // ❌ Business validation in Repository
        if (student.getAge() < 16) {
            throw new IllegalArgumentException("Too young");
        }
        return doSave(student);
    }
}
```

```java
// GOOD - Repository only persists
@Repository
public class StudentRepository {
    public Student save(Student student) {  // ✅ Only persistence
        return doSave(student);
    }
}
```

---

## 🎓 Practice exercises

### 📝 **Exercise 1: Identify the layer**
For each functionality, indicate which layer it should go in:

1. Validate that an email has correct format → **Model** (basic validation)
2. Verify that a student is not duplicated → **Service** (business rule)
3. Save a student to JSON file → **Repository** (persistence)
4. Receive a POST request → **Controller** (HTTP)
5. Calculate a student's age → **Service** (business logic)

### 📝 **Exercise 2: Refactor this bad code**
```java
// Code with mixed architecture - Fix it!
@RestController
public class BadStudentController {
    
    @PostMapping("/students")
    public String createStudent(@RequestBody String json) throws IOException {
        // Manual JSON parsing
        ObjectMapper mapper = new ObjectMapper();
        Student student = mapper.readValue(json, Student.class);
        
        // Validation in Controller (BAD)
        if (student.getName() == null || student.getName().trim().isEmpty()) {
            return "Error: Name is required";
        }
        
        // Direct file access (BAD)
        File file = new File("students.json");
        List<Student> students = mapper.readValue(file, new TypeReference<List<Student>>(){});
        
        // Business logic in Controller (BAD)
        for (Student s : students) {
            if (s.getEmail().equals(student.getEmail())) {
                return "Error: Email already exists";
            }
        }
        
        // More persistence in Controller (BAD)
        student.setId(students.size() + 1);
        students.add(student);
        mapper.writeValue(file, students);
        
        return "Student created successfully";
    }
}
```

**Solution:** Create the 4 separate layers and move each responsibility to its corresponding place.

---

## 🔗 Next steps

Once you master this basic architecture, the next concepts will be:

1. **DTOs (Data Transfer Objects)** - To separate internal from external models
2. **Mappers** - To convert between DTOs and Entities
3. **Specifications** - For complex queries
4. **Transactions** - For atomic operations
5. **Security** - For authentication and authorization
6. **Caching** - To optimize performance

---

## 🎉 Conclusion

Layered architecture isn't just a "best practice", it's **fundamental** for:
- ✅ Writing maintainable and scalable code
- ✅ Working efficiently in teams  
- ✅ Adapting to technological changes
- ✅ Getting a job in the industry

**Remember:** Every time you write code, ask yourself:
- Is this responsibility in the correct layer?
- Can I change one layer without affecting others?
- Can I test this functionality separately?

If the answer is **YES**, you're on the right track. If it's **NO**, refactor until it is.

---

*💡 **Final tip:** You'll see this architecture in Spring Boot, .NET Core, Django, Express.js... It's **universal** in software development. Master it and you'll have a solid foundation for any technology!*