package com.ufv.dis.p7.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufv.dis.p7.model.Subject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class SubjectFileRepository {

    private final ObjectMapper mapper = new ObjectMapper();
    private final Map<Integer, Subject> data = new ConcurrentHashMap<>();

    @Value("${dis.subjects.file:./data/subjects.json}")
    private String filePath;

    @PostConstruct
    public synchronized void init() {
        try {
            File f = new File(filePath);
            if (!f.exists()) {
                f.getParentFile().mkdirs();
                mapper.writeValue(f, new ArrayList<Subject>());
            }
            String json = new String(Files.readAllBytes(f.toPath()));
            List<Subject> list = mapper.readValue(json, new TypeReference<List<Subject>>(){});
            data.clear();
            for (Subject s : list) data.put(s.getId(), s);
        } catch (Exception e) {
            throw new RuntimeException("Cannot load subjects file: " + e.getMessage(), e);
        }
    }

    private synchronized void persist() {
        try {
            File f = new File(filePath);
            mapper.writerWithDefaultPrettyPrinter().writeValue(f, new ArrayList<>(data.values()));
        } catch (Exception e) {
            throw new RuntimeException("Cannot persist subjects file: " + e.getMessage(), e);
        }
    }

    public List<Subject> findAll() { return new ArrayList<>(data.values()); }
    public Optional<Subject> findById(int id) { return Optional.ofNullable(data.get(id)); }

    public Subject create(Subject s) {
        if (data.containsKey(s.getId()))
            throw new IllegalArgumentException("Subject with id " + s.getId() + " already exists");
        data.put(s.getId(), s);
        persist();
        return s;
    }

    public Subject update(int id, Subject s) {
        if (!data.containsKey(id))
            throw new NoSuchElementException("Subject with id " + id + " not found");
        s.setId(id);
        data.put(id, s);
        persist();
        return s;
    }

    public void delete(int id) {
        if (!data.containsKey(id))
            throw new NoSuchElementException("Subject with id " + id + " not found");
        data.remove(id);
        persist();
    }
}
