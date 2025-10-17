package com.ufv.dis.p7.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class Subject {
    @NotNull
    private Integer id;
    @NotBlank
    private String code;
    @NotBlank
    private String name;
    @Min(1) @Max(30)
    private int ects;

    public Subject() {}

    public Subject(Integer id, String code, String name, int ects) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.ects = ects;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getEcts() { return ects; }
    public void setEcts(int ects) { this.ects = ects; }
}
