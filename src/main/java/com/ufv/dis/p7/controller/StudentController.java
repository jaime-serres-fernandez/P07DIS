package com.ufv.dis.p7.controller;

import com.ufv.dis.p7.api.NotFoundException;
import com.ufv.dis.p7.model.Student;
import com.ufv.dis.p7.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }
    
    @GetMapping("/test")
    public String test() {
    return "API is working";
    }
    @GetMapping
    public List<Student> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getById(@PathVariable("id") int id) {
        Student s = service.getById(id);
        if (s == null) throw new NotFoundException("Student with id " + id + " not found");
        return ResponseEntity.ok(s);
    }

    @PostMapping
    public ResponseEntity<Student> create(@Valid @RequestBody Student s) {
        Student created = service.create(s);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Student> update(@PathVariable("id") int id, @Valid @RequestBody Student s) {
        Student updated = service.update(id, s);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
