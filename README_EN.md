# P7 · REST Microservice with Spring Boot (Students & Subjects & Enrollments)

## What will you learn?
- Create a **REST microservice** with **Spring Boot** + **Maven**.
- Implement **CRUDs** for `Students`, `Subjects` and `Enrollments` with HTTP endpoints.
- Persist data in **JSON files** (you worked on this in P5).
- Test your API with Thunder Client.
- Apply **Git Flow** in feature development.

---

## 0) Requirements
- **Java 21** (Corretto recommended).
- **Maven**.
- Visual Studio Code with Java and Thunder Client extensions.

---

## 1) Clone and open the project
This repo already contains a functional base. Your job will be to **complete** or **improve** the indicated parts.

```bash
mvn -q package
mvn -q spring-boot:run
```
The API exposes `http://localhost:8080/api/students`.

---

## 2) Endpoints
- `GET /api/students` → lists all.
- `GET /api/students/{id}` → gets one.
- `POST /api/students` → creates (JSON body).
- `PUT /api/students/{id}` → updates.
- `DELETE /api/students/{id}` → deletes.

## Test Endpoints with Thunder Client
- Open the extension in Visual Studio Code, and click on "New Request"
- Start by testing a GET on "http://localhost:8080/api/students"
    1. List all students
    Method: GET
    URL: http://localhost:8080/api/students
    Body: (not applicable)
    Expected: 200 response with a JSON array of students.

    2. Get a student by ID
    Method: GET
    URL: http://localhost:8080/api/students/1
    Body: (not applicable)
    Expected: 200 response with the student whose id is 1.

    3. Create a new student (put the json data in the **Body** in thunder client)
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
    Expected: 201 response with the created object.

4. Update an existing student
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
    Expected: 200 response with the updated object.

> **Notes**
> - Basic validations are done with `jakarta.validation` (name/email required, valid email).
> - The repository automatically persists to `./data/students.json`.

---

## 3) Project structure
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

## 4) Git Flow - Development Methodology

This practice must be carried out using **Git Flow** to organize development into features. You must create and develop the following **features**:

### Features for PART 1 (Guided - Students & Subjects):
1. **feature/students-crud** - Implement and complete Students CRUD
2. **feature/subjects-model-repository** - Create Subject model and repository  
3. **feature/subjects-service-controller** - Implement Subjects service and controller

### Features for PART 2 (Independent - Enrollments):
4. **feature/enrollments-model** - Create Enrollment model and validations
5. **feature/enrollments-crud** - Implement complete Enrollments CRUD  
6. **feature/enrollments-business-logic** - Add business logic (limits, extra validations)

**Git Flow Process:**
- Create each feature from `develop`
- Fully develop the functionality in the feature branch
- Merge to `develop` when finished
- Finally, merge `develop` to `master`

> **Note:** You don't need to include Git commands in the delivery, but you must follow this structure of organized branches and commits.

---

## 5) What is evaluated (complete rubric)

### Part 1 - Base Functionality (2.7/10):
- **CRUD Students**: GET all, POST create, GET by id, PUT update, DELETE.
- **CRUD Subjects**: GET all, POST create, GET by id, PUT update, DELETE.
- **Persistence** in JSON files correct.

### Git Flow (2.6/10):
- Correct branch structure (individual features). (REMEMBER git flow feature publish before finish)
- Organized and descriptive commits.
- Correct merge of features to develop and develop to master.

### Part 2 - Extended Functionality (2.7/10):
- **CRUD Enrollments** complete and functional.
- **Business logic** implemented correctly.
- **Validations** and appropriate error handling.

### Thunder Client Evidence (2.0/10):
- **5 specific screenshots** of Thunder Client working in VS Code.
- **Exact names** required (case sensitive).
- **Location**: `evidencias/` folder in the repository.
- **⚠️ Without evidence = maximum 8/10 in the practice**

---

## 6) Tips
- If port 8080 is busy, change `server.port` in `application.properties` **and** adjust `BASE_URL` in `grades/p7.py`.
- If using Windows, avoid paths with spaces in the repo path.
- Use Thunder Client or Postman for more comfortable testing.

---

# PART 1: **Subjects** API — Student Guide

## 0) Requirements and starting point
- **P7** project working (endpoints for `Students` OK).
- Server running on `http://localhost:8080` (or the port you use).

> **Tip:** If you use `spring-boot-devtools` (in POM.XML), it can restart automatically when **saving**. If not, **restart** the server after code changes.

---

## 1) Define the **Subject** model
Create the `Subject` class in `src/main/java/com/ufv/dis/p7/model/Subject.java`:

```java
package com.ufv.dis.p7.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class Subject {
    @NotNull
    private Integer id;          // Unique identifier

    @NotBlank
    private String code;         // Subject code, e.g. "DIS", "IP", "SO2"

    @NotBlank
    private String name;         // Name, e.g. "Software Development and Integration"

    @Min(1) @Max(30)
    private int ects;            // ECTS credits (1..30)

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

**Used validations:**
- `@NotNull` on `id` so it's present in **POST**.
- `@NotBlank` on `code` and `name` so they don't come empty.
- `@Min/@Max` to limit `ects` to a reasonable range.

---

## 2) Create initial **JSON** data
Create `data/subjects.json` with example content:

```json
[
  { "id": 1, "code": "DIS", "name": "Software Development and Integration", "ects": 6 },
  { "id": 2, "code": "IP",  "name": "Introduction to Programming",      "ects": 6 },
  { "id": 3, "code": "SO2", "name": "Operating Systems II",               "ects": 6 }
]
```

Make sure the `data/` folder **exists** in the project root.

---

## 3) Configure the file **path** in `application.properties`
Add (or confirm) this line in `src/main/resources/application.properties`:

```properties
dis.subjects.file=./data/subjects.json
```

> You can change the path if needed, but remember to **create the file** and ensure the application has write permissions.

---

## 4) Implement the **Repository** (`SubjectFileRepository`)
Create `src/main/java/com/ufv/dis/p7/repository/SubjectFileRepository.java` (based on Students):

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
        s.setId(id); // URL id takes precedence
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

## 5) Implement the **Service** (`SubjectService`)
Create `src/main/java/com/ufv/dis/p7/service/SubjectService.java`:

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

## 6) Expose **endpoints** in the **Controller**
Create `src/main/java/com/ufv/dis/p7/controller/SubjectController.java`:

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

> **Note about `id`:** in `PUT /api/subjects/{id}` the **URL id** is used; if `id` comes in the body, it's **overwritten** with the URL one (same as we did with Students).

---

## 7) Error handling
Reuse your `GlobalExceptionHandler`. If you want to distinguish *not found* for Subjects, you can catch `NoSuchElementException`:

```java
@ExceptionHandler(NoSuchElementException.class)
public ResponseEntity<ApiError> handleNoSuch(NoSuchElementException ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(ex.getMessage(), HttpStatus.NOT_FOUND));
}
```

---

## 8) Test with **Thunder Client**
1. **GET all**
   - `GET http://localhost:8080/api/subjects`
2. **GET by id**
   - `GET http://localhost:8080/api/subjects/1`
3. **POST create**
   - `POST http://localhost:8080/api/subjects`
   - Headers: `Content-Type: application/json`
   - Body (JSON):
     ```json
     { "id": 99, "code": "ALG", "name": "Linear Algebra", "ects": 6 }
     ```
4. **PUT update**
   - `PUT http://localhost:8080/api/subjects/99`
   - Headers: `Content-Type: application/json`
   - Body (JSON):
     ```json
     { "id": 99, "code": "ALG", "name": "Linear Algebra (Updated)", "ects": 6 }
     ```
5. **DELETE**
   - `DELETE http://localhost:8080/api/subjects/99`

**Expected codes:** 200 (GET/PUT), 201 (POST), 204 (DELETE), 400 (validation), 404 (not found).

---

## 9) Delivery checklist
- [ ] `Subject.java` created with validations.
- [ ] `data/subjects.json` created with valid content.
- [ ] `dis.subjects.file` configured.
- [ ] `SubjectFileRepository`, `SubjectService`, `SubjectController` implemented.
- [ ] Endpoints tested in Thunder Client with all 5 CRUD operations.
- [ ] **Clear** error messages (400/404) thanks to `GlobalExceptionHandler`.

---

## 10) (Optional) Interesting extensions
- **Search by code**: `GET /api/subjects/search?code=DIS`.
- **Partial PATCH** to update only one field.
- **Extra validation**: `code` in uppercase with a `@Pattern` (`^[A-Z0-9]{2,8}$`).

---

## 11) Frequently asked questions
- **Do I need to restart when changing code?** Yes, unless you use **DevTools** (automatic restart on save).
- **Should I send `id` in the body when doing `PUT`?** You can, but it's ignored if it differs; **send the correct id in the URL**.
- **Can I reuse Students classes?** Yes: pattern and structure are the same.

Let's go! 🚀

---

# PART 2: **Enrollments** API — Independent Development

> **⚠️ ATTENTION:** You must develop this part **ON YOUR OWN**, without complete code guidance. You only have specifications and some tips. It's your time to show what you've learned!

## Learning objectives
- Apply patterns learned in Students/Subjects to a new entity.
- Implement **relationships** between entities (Student ↔ Subject).
- Add more complex **business logic**.
- Develop **autonomously** following specifications.

---

## `Enrollment` model specifications

### Required fields:
- `id` (Integer): Unique enrollment identifier
- `studentId` (Integer): ID of the enrolled student
- `subjectId` (Integer): ID of the subject  
- `enrollmentDate` (LocalDate): Enrollment date
- `grade` (Double, optional): Final grade (0.0 - 10.0, can be null)
- `status` (String): Enrollment status ("ACTIVE", "COMPLETED", "DROPPED")

### Required validations:
- `id`, `studentId`, `subjectId` are mandatory (`@NotNull`)
- `enrollmentDate` mandatory and cannot be future
- `grade` if present must be between 0.0 and 10.0
- `status` must be one of the allowed values
- **Business rule**: Cannot have duplicate enrollments (same student + subject)

---

## Required endpoints

```
GET    /api/enrollments              → Lists all enrollments
GET    /api/enrollments/{id}         → Gets an enrollment by ID
POST   /api/enrollments              → Creates new enrollment
PUT    /api/enrollments/{id}         → Updates enrollment
DELETE /api/enrollments/{id}         → Deletes enrollment

GET    /api/enrollments/student/{studentId}  → Enrollments of a student
GET    /api/enrollments/subject/{subjectId}  → Enrollments of a subject
PUT    /api/enrollments/{id}/grade   → Updates only the grade (body: {"grade": 8.5})
```

---

## Required extra functionalities

### 1. Existence validation
- When creating/updating an `Enrollment`, verify that `studentId` and `subjectId` exist in their respective repositories.
- If they don't exist, return 400 error with clear message.

### 2. Duplicate prevention
- Don't allow enrolling the same student in the same subject twice.
- If it already exists, return 409 error (Conflict) with descriptive message.

### 3. Statistics endpoint (optional but recommended)
```
GET /api/enrollments/stats → {
  "totalEnrollments": 150,
  "activeEnrollments": 120,
  "completedEnrollments": 25,
  "averageGrade": 7.2
}
```

---

## File structure to create

```
src/main/java/com/ufv/dis/p7/
├── model/Enrollment.java
├── repository/EnrollmentFileRepository.java  
├── service/EnrollmentService.java
└── controller/EnrollmentController.java

data/enrollments.json  (create with example data)
```

---

## Implementation tips

### Example data for `data/enrollments.json`:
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

### Configuration in `application.properties`:
```properties
dis.enrollments.file=./data/enrollments.json
```

### Validations with Jakarta:
- `@NotNull`, `@PastOrPresent`, `@DecimalMin`, `@DecimalMax`
- `@Pattern` to validate status
- Custom validation to prevent duplicates (implement in service)

### Date handling:
- Use `LocalDate` for `enrollmentDate`
- Jackson serializes it automatically as "2024-09-01"

---

## Testing with Thunder Client

### Mandatory test cases:
1. **Create valid enrollment** → 201
2. **Create enrollment with non-existent student** → 400  
3. **Create duplicate enrollment** → 409
4. **List enrollments of a student** → 200 with array
5. **Update only the grade** → 200
6. **Get statistics** → 200 with stats JSON

---

## Specific evaluation criteria

- [ ] **Model** `Enrollment` with all validations
- [ ] **Repository** functional with JSON persistence
- [ ] **Service** with business logic (existence and duplicate validations)
- [ ] **Controller** with all specified endpoints
- [ ] **Error handling** appropriate (400, 404, 409)
- [ ] **Extra endpoints** (by student, by subject, update grade)
- [ ] **Test data** working correctly

---

## 🚨 Important
- **NO complete reference code** for this part
- You must **adapt** the Students/Subjects patterns
- **Think** about necessary business validations
- **Test** exhaustively with Thunder Client
- **Organize** your code following the same conventions

## 💡 Stuck?
1. Review how `StudentFileRepository` is implemented 
2. Observe the `StudentController` pattern
3. Analyze the `Student` model validations
4. Reuse the existing `GlobalExceptionHandler`

---

**It's your time to shine as a developer!** 🌟

---

# EVIDENCE: Thunder Client Screenshots (2.0/10)

## 📸 Evidence Requirements

To get the **maximum grade (10/10)**, you must include **screenshots** that demonstrate your API working with **Thunder Client** in Visual Studio Code.

### Required Screenshots

You must upload **5 specific screenshots** to the `evidencias/` folder with these **EXACT** names (case sensitive):

1. **`ThunderClient_GET_Students.png`** or **`.jpg`**
   - Screenshot of `GET /api/students` showing list of students
   - Must show URL, GET method, and JSON response with array of students

2. **`ThunderClient_POST_Students.png`** or **`.jpg`**
   - Screenshot of `POST /api/students` creating a new student
   - Must show JSON body in Thunder Client and 201 Created response

3. **`ThunderClient_GET_Subjects.png`** or **`.jpg`**
   - Screenshot of `GET /api/subjects` showing list of subjects
   - Must show JSON response with array of subjects

4. **`ThunderClient_POST_Enrollments.png`** or **`.jpg`**
   - Screenshot of `POST /api/enrollments` creating a new enrollment
   - Must show JSON body and 201 Created response

5. **`ThunderClient_GET_Enrollments_Student.png`** or **`.jpg`**
   - Screenshot of `GET /api/enrollments/student/{id}` showing enrollments of a student
   - Must show URL with specific ID and JSON response

### 📋 Evidence Checklist

- [ ] All 5 screenshots are in the `evidencias/` folder
- [ ] Names are **exactly** as specified (case sensitive)
- [ ] Format `.png` or `.jpg`
- [ ] **Thunder Client** in **Visual Studio Code** clearly visible
- [ ] Each screenshot shows **URL**, **HTTP method**, and **response**
- [ ] Responses show **real data** from your working API

### ⚠️ Important

- **Wrong names = 0 points** in evidence
- Screenshots must show **your API actually working**
- Will be manually reviewed to verify authenticity
- Must be taken in **Visual Studio Code** with **Thunder Client**

### 💡 Tips for Screenshots

1. **Make sure** the complete Thunder Client interface is visible
2. **Include** both the request (URL, method, body) and response
3. **Use realistic data** in your tests
4. **Verify** status codes are correct (200, 201, etc.)
5. **Save** screenshots with **adequate resolution** (readable)

---

**Evidence is key to demonstrate your API works correctly!** 📋✅