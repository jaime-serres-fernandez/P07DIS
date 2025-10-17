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
