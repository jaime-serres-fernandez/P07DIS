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
