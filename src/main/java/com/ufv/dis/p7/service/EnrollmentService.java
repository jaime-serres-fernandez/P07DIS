package com.ufv.dis.p7.service;

import com.ufv.dis.p7.model.Enrollment;
import com.ufv.dis.p7.repository.EnrollmentFileRepository;
import com.ufv.dis.p7.repository.StudentFileRepository;
import com.ufv.dis.p7.repository.SubjectFileRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class EnrollmentService {

    private final EnrollmentFileRepository repo;
    private final StudentFileRepository studentRepo;
    private final SubjectFileRepository subjectRepo;

    public EnrollmentService(EnrollmentFileRepository repo, StudentFileRepository studentRepo, SubjectFileRepository subjectRepo) {
        this.repo = repo;
        this.studentRepo = studentRepo;
        this.subjectRepo = subjectRepo;
    }

    public List<Enrollment> getAll() { return repo.findAll(); }

    public Enrollment getById(int id) { return repo.findById(id).orElseThrow(() -> new NoSuchElementException("Enrollment not found")); }

    public Enrollment create(Enrollment e) {
        studentRepo.findById(e.getStudentId()).orElseThrow(() -> new IllegalArgumentException("Student with id " + e.getStudentId() + " not found"));
        subjectRepo.findById(e.getSubjectId()).orElseThrow(() -> new IllegalArgumentException("Subject with id " + e.getSubjectId() + " not found"));
        if (repo.findAll().stream().anyMatch(existing -> existing.getStudentId().equals(e.getStudentId()) && existing.getSubjectId().equals(e.getSubjectId()))) {
            throw new IllegalStateException("Enrollment for student " + e.getStudentId() + " and subject " + e.getSubjectId() + " already exists");
        }
        return repo.create(e);
    }

    public Enrollment update(int id, Enrollment e) {
        studentRepo.findById(e.getStudentId()).orElseThrow(() -> new IllegalArgumentException("Student with id " + e.getStudentId() + " not found"));
        subjectRepo.findById(e.getSubjectId()).orElseThrow(() -> new IllegalArgumentException("Subject with id " + e.getSubjectId() + " not found"));
        Enrollment existing = getById(id);
        if (!existing.getStudentId().equals(e.getStudentId()) || !existing.getSubjectId().equals(e.getSubjectId())) {
            if (repo.findAll().stream().anyMatch(other -> other.getStudentId().equals(e.getStudentId()) && other.getSubjectId().equals(e.getSubjectId()) && !other.getId().equals(id))) {
                throw new IllegalStateException("Enrollment for student " + e.getStudentId() + " and subject " + e.getSubjectId() + " already exists");
            }
        }
        return repo.update(id, e);
    }

    public void delete(int id) { repo.delete(id); }

    public List<Enrollment> getByStudentId(int studentId) { return repo.findByStudentId(studentId); }

    public List<Enrollment> getBySubjectId(int subjectId) { return repo.findBySubjectId(subjectId); }

    public Enrollment updateGrade(int id, Double grade) {
        Enrollment e = getById(id);
        e.setGrade(grade);
        return repo.update(id, e);
    }

    public Map<String, Object> getStats() {
        List<Enrollment> all = getAll();
        long total = all.size();
        long active = all.stream().filter(e -> "ACTIVE".equals(e.getStatus())).count();
        long completed = all.stream().filter(e -> "COMPLETED".equals(e.getStatus())).count();
        double averageGrade = all.stream().filter(e -> e.getGrade() != null).mapToDouble(Enrollment::getGrade).average().orElse(0.0);
        return Map.of(
                "totalEnrollments", total,
                "activeEnrollments", active,
                "completedEnrollments", completed,
                "averageGrade", averageGrade
        );
    }
}
