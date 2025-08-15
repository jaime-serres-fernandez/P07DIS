package com.ufv.dis.p7.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufv.dis.p7.api.NotFoundException;
import com.ufv.dis.p7.model.Student;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class StudentFileRepository {

    private final ObjectMapper mapper = new ObjectMapper();
    private final Map<Integer, Student> data = new ConcurrentHashMap<>();

    @Value("${dis.students.file:./data/students.json}")
    private String filePath;

    @PostConstruct
    public synchronized void init() {
        try {
            File f = new File(filePath);
            if (!f.exists()) {
                // Ensure parent directory exists
                f.getParentFile().mkdirs();
                mapper.writeValue(f, new ArrayList<Student>());
            }
            String json = new String(Files.readAllBytes(f.toPath()));
            List<Student> list = mapper.readValue(json, new TypeReference<List<Student>>(){});
            data.clear();
            for (Student s : list) {
                data.put(s.getId(), s);
            }
        } catch (IOException e) {
            throw new RuntimeException("Cannot load students file: " + e.getMessage(), e);
        }
    }

    private synchronized void persist() {
        try {
            File f = new File(filePath);
            mapper.writerWithDefaultPrettyPrinter().writeValue(f, new ArrayList<>(data.values()));
        } catch (IOException e) {
            throw new RuntimeException("Cannot persist students file: " + e.getMessage(), e);
        }
    }

    public List<Student> findAll() {
        return new ArrayList<>(data.values());
    }

    public Optional<Student> findById(int id) {
        return Optional.ofNullable(data.get(id));
    }

    public Student create(Student s) {
        if (data.containsKey(s.getId())) {
            throw new IllegalArgumentException("Student with id " + s.getId() + " already exists");
        }
        data.put(s.getId(), s);
        persist();
        return s;
    }

    public Student update(int id, Student s) {
        if (!data.containsKey(id)) {
            throw new NotFoundException("Student with id " + id + " not found");
        }
        s.setId(id);
        data.put(id, s);
        persist();
        return s;
    }

    public void delete(int id) {
        if (!data.containsKey(id)) {
            throw new NotFoundException("Student with id " + id + " not found");
        }
        data.remove(id);
        persist();
    }
}
