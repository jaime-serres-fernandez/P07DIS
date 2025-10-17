package com.ufv.dis.p7.model;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public class Enrollment {
    @NotNull
    private Integer id;

    @NotNull
    private Integer studentId;

    @NotNull
    private Integer subjectId;

    @NotNull
    @PastOrPresent
    private LocalDate enrollmentDate;

    @DecimalMin("0.0")
    @DecimalMax("10.0")
    private Double grade;

    @NotNull
    @Pattern(regexp = "ACTIVE|COMPLETED|DROPPED")
    private String status;

    public Enrollment() {}

    public Enrollment(Integer id, Integer studentId, Integer subjectId, LocalDate enrollmentDate, Double grade, String status) {
        this.id = id;
        this.studentId = studentId;
        this.subjectId = subjectId;
        this.enrollmentDate = enrollmentDate;
        this.grade = grade;
        this.status = status;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }
    public Integer getSubjectId() { return subjectId; }
    public void setSubjectId(Integer subjectId) { this.subjectId = subjectId; }
    public LocalDate getEnrollmentDate() { return enrollmentDate; }
    public void setEnrollmentDate(LocalDate enrollmentDate) { this.enrollmentDate = enrollmentDate; }
    public Double getGrade() { return grade; }
    public void setGrade(Double grade) { this.grade = grade; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
