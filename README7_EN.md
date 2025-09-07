# P7 · REST Microservice with Spring Boot (Students)

## What will you learn?
- Create a **REST microservice** with **Spring Boot** + **Maven**.
- Implement a **CRUD** for `Students` with HTTP endpoints.
- Persist data in a **JSON file** (you worked on this in P5).
- Test your API with Thunder Client.

---

## 0) Requirements
- **Java 21** (Corretto recommended).
- **Maven**.
- Visual Studio Code with Java extensions and Thunder Client.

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
- `GET /api/students` → list all.
- `GET /api/students/{id}` → get one.
- `POST /api/students` → create (JSON body).
- `PUT /api/students/{id}` → update.
- `DELETE /api/students/{id}` → delete.

## Test Endpoints with Thunder Client
- Open the extension in Visual Studio Code and click "New Request".
- Start testing a GET at "http://localhost:8080/api/students".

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

3. Create a new student (put the JSON data in the **Body** in Thunder Client)  
   Method: POST  
   URL: http://localhost:8080/api/students  
   Headers:  
   Content-Type: application/json  
   Body (JSON):  
   ```json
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
   ```json
   {
       "name": "Updated Student",
       "email": "updated@student.com"
   }
   ```  
   Expected: 200 response with the updated object.

> **Notes**  
> - Basic validations are done with `jakarta.validation` (name/email required, valid email).  
> - The repository automatically persists in `./data/students.json`.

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

## 4) What is evaluated (minimum rubric of the checker)
- **Startup** of the service (endpoint `/api/students` responds 200).
- **GET all** returns a JSON array.
- **POST** creates a student (201) and **persists** in the file.
- **GET by id** returns the created student (200).
- **PUT** updates (200).
- **DELETE** deletes (204) and is reflected in the JSON.

---

## 5) Tips
- If port 8080 is busy, change `server.port` in `application.properties` **and** adjust `BASE_URL` in `grades/p7.py`.
- On Windows, avoid paths with spaces in the repo path.
- Use Thunder Client or Postman for easier testing.

---

# P7 · Extension: **Subjects** API — Student Guide (this is what you must complete to pass this practice)

## 0) Requirements and starting point
- **P7** project working (Students endpoints OK).
- The server running on `http://localhost:8080` (or the port you use).

> **Tip:** If you use `spring-boot-devtools` (in POM.XML), saving may restart automatically. If not, **restart** the server after code changes.

---

## 1) Define the **model** `Subject`
Create the class `Subject` in `src/main/java/com/ufv/dis/p7/model/Subject.java`:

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
    private String code;         // Subject code, e.g., "DIS", "IP", "SO2"

    @NotBlank
    private String name;         // Name, e.g., "Software Development and Integration"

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

**Validations used:**
- `@NotNull` on `id` so it is present in **POST**.
- `@NotBlank` on `code` and `name` so they are not empty.
- `@Min/@Max` to limit `ects` to a reasonable range.

---

## 2) Create the **initial data JSON**
Create `data/subjects.json` with example content:

```json
[
  { "id": 1, "code": "DIS", "name": "Software Development and Integration", "ects": 6 },
  { "id": 2, "code": "IP",  "name": "Introduction to Programming",          "ects": 6 },
  { "id": 3, "code": "SO2", "name": "Operating Systems II",                 "ects": 6 }
]
```

Ensure that the `data/` folder **exists** at the root of the project.

---

## 3) Configure the **file path** in `application.properties`
Add (or confirm) this line in `src/main/resources/application.properties`:

```properties
dis.subjects.file=./data/subjects.json
```

> You can change the path if needed, but remember to **create the file** and ensure the application has write permissions.

---

## 4) Implement the **Repository** (`SubjectFileRepository`)
Create `src/main/java/com/ufv/dis/p7/repository/SubjectFileRepository.java` (based on Students):

*(full implementation provided in Spanish file, unchanged)*

---

## 5) Implement the **Service** (`SubjectService`)
Create `src/main/java/com/ufv/dis/p7/service/SubjectService.java`:

*(full implementation provided in Spanish file, unchanged)*

---

## 6) Expose **endpoints** in the **Controller**
Create `src/main/java/com/ufv/dis/p7/controller/SubjectController.java`:

*(full implementation provided in Spanish file, unchanged)*

> **Note on `id`:** in `PUT /api/subjects/{id}` the **URL id** is used; if `id` comes in the body, it is **overwritten** by the URL (same as we did with Students).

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
- [ ] Endpoints tested in Thunder Client with the 5 CRUD operations.
- [ ] **Clear** error messages (400/404) thanks to `GlobalExceptionHandler`.

---

## 10) (Optional) Interesting extensions
- **Search by code**: `GET /api/subjects/search?code=DIS`.
- **Partial PATCH** to update only one field.
- **Extra validation**: `code` uppercase with a `@Pattern` (`^[A-Z0-9]{2,8}$`).

---

## 11) FAQ
- **Do I need to restart after code changes?** Yes, unless you use **DevTools** (auto restart on save).  
- **Do I need to send `id` in the body for `PUT`?** You can, but it is ignored if different; **send the correct id in the URL**.  
- **Can I reuse classes from Students?** Yes: the pattern and structure are the same.

Go for it! 🚀
