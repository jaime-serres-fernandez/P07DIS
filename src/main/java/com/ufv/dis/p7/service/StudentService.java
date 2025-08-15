package com.ufv.dis.p7.service;

import com.ufv.dis.p7.model.Student;
import com.ufv.dis.p7.repository.StudentFileRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {
    private final StudentFileRepository repository;

    public StudentService(StudentFileRepository repository) {
        this.repository = repository;
    }

    public List<Student> getAll() { return repository.findAll(); }

    public Student getById(int id) { return repository.findById(id).orElse(null); }

    public Student create(Student s) { return repository.create(s); }

    public Student update(int id, Student s) { return repository.update(id, s); }

    public void delete(int id) { repository.delete(id); }
}
