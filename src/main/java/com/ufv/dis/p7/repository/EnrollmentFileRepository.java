package com.ufv.dis.p7.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufv.dis.p7.model.Enrollment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class EnrollmentFileRepository {

    private final ObjectMapper mapper = new ObjectMapper();
    private final Map<Integer, Enrollment> data = new ConcurrentHashMap<>();

    @Value("${dis.enrollments.file:./data/enrollments.json}")
    private String filePath;

    @PostConstruct
    public synchronized void init() {
        try {
            File f = new File(filePath);
            if (!f.exists()) {
                f.getParentFile().mkdirs();
                mapper.writeValue(f, new ArrayList<Enrollment>());
            }
            String json = new String(Files.readAllBytes(f.toPath()));
            List<Enrollment> list = mapper.readValue(json, new TypeReference<List<Enrollment>>(){});
            data.clear();
            for (Enrollment e : list) data.put(e.getId(), e);
        } catch (Exception e) {
            throw new RuntimeException("Cannot load enrollments file: " + e.getMessage(), e);
        }
    }

    private synchronized void persist() {
        try {
            File f = new File(filePath);
            mapper.writerWithDefaultPrettyPrinter().writeValue(f, new ArrayList<>(data.values()));
        } catch (Exception e) {
            throw new RuntimeException("Cannot persist enrollments file: " + e.getMessage(), e);
        }
    }

    public List<Enrollment> findAll() { return new ArrayList<>(data.values()); }
    public Optional<Enrollment> findById(int id) { return Optional.ofNullable(data.get(id)); }

    public Enrollment create(Enrollment e) {
        if (data.containsKey(e.getId()))
            throw new IllegalArgumentException("Enrollment with id " + e.getId() + " already exists");
        data.put(e.getId(), e);
        persist();
        return e;
    }

    public Enrollment update(int id, Enrollment e) {
        if (!data.containsKey(id))
            throw new NoSuchElementException("Enrollment with id " + id + " not found");
        e.setId(id);
        data.put(id, e);
        persist();
        return e;
    }

    public void delete(int id) {
        if (!data.containsKey(id))
            throw new NoSuchElementException("Enrollment with id " + id + " not found");
        data.remove(id);
        persist();
    }

    public List<Enrollment> findByStudentId(int studentId) {
        return data.values().stream().filter(e -> e.getStudentId().equals(studentId)).collect(Collectors.toList());
    }

    public List<Enrollment> findBySubjectId(int subjectId) {
        return data.values().stream().filter(e -> e.getSubjectId().equals(subjectId)).collect(Collectors.toList());
    }
}
