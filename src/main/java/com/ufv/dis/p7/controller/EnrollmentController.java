package com.ufv.dis.p7.controller;

import com.ufv.dis.p7.model.Enrollment;
import com.ufv.dis.p7.service.EnrollmentService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private static final Logger log = LoggerFactory.getLogger(EnrollmentController.class);
    private final EnrollmentService service;

    public EnrollmentController(EnrollmentService service) {
        this.service = service;
    }

    @GetMapping
    public List<Enrollment> getAll() {
        log.info("GET /api/enrollments");
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Enrollment> getById(@PathVariable("id") int id) {
        log.info("GET /api/enrollments/{}", id);
        try {
            return ResponseEntity.ok(service.getById(id));
        } catch (NoSuchElementException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<Enrollment> create(@Valid @RequestBody Enrollment e) {
        log.info("POST /api/enrollments");
        try {
            Enrollment created = service.create(e);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(null);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Enrollment> update(@PathVariable("id") int id, @Valid @RequestBody Enrollment e) {
        log.info("PUT /api/enrollments/{}", id);
        try {
            Enrollment updated = service.update(id, e);
            return ResponseEntity.ok(updated);
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(null);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") int id) {
        log.info("DELETE /api/enrollments/{}", id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/student/{studentId}")
    public List<Enrollment> getByStudentId(@PathVariable("studentId") int studentId) {
        log.info("GET /api/enrollments/student/{}", studentId);
        return service.getByStudentId(studentId);
    }

    @GetMapping("/subject/{subjectId}")
    public List<Enrollment> getBySubjectId(@PathVariable("subjectId") int subjectId) {
        log.info("GET /api/enrollments/subject/{}", subjectId);
        return service.getBySubjectId(subjectId);
    }

    @PutMapping("/{id}/grade")
    public ResponseEntity<Enrollment> updateGrade(@PathVariable("id") int id, @RequestBody Map<String, Double> body) {
        log.info("PUT /api/enrollments/{}/grade", id);
        Double grade = body.get("grade");
        if (grade == null || grade < 0.0 || grade > 10.0) {
            return ResponseEntity.badRequest().build();
        }
        Enrollment updated = service.updateGrade(id, grade);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        log.info("GET /api/enrollments/stats");
        return service.getStats();
    }
}
