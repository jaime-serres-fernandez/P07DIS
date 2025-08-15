# P7 · Microservicio REST con Spring Boot (Students)

## ¿Qué vas a aprender?
- Crear un **microservicio REST** con **Spring Boot** + **Maven**.
- Implementar un **CRUD** de `Students` con endpoints HTTP.
- Persistir datos en un **archivo JSON** (lo trabajaste en P5).
- Probar tu API con Thunder Client.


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

## 4) Qué se evalúa (rubrica mínima del checker)
- **Arranque** del servicio (endpoint `/api/students` responde 200).
- **GET all** retorna un array JSON.
- **POST** crea un estudiante (201) y **persiste** en el archivo.
- **GET by id** devuelve el creado (200).
- **PUT** actualiza (200).
- **DELETE** elimina (204) y queda reflejado en el JSON.

---

## 5) Tips
- Si el puerto 8080 está ocupado, cambia `server.port` en `application.properties` **y** ajusta `BASE_URL` en `grades/p7.py`.
- Si usas Windows, evita rutas con espacios en el path del repo.
- Usa Thunder Client o Postman para probar más cómodo.


