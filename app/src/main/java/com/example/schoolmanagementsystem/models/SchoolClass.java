package com.example.schoolmanagementsystem.models;

import java.io.Serializable;

/**
 * SchoolClass model class representing a class/grade
 */
public class SchoolClass implements Serializable {

    private String id;
    private String name; // e.g., "Grade 10", "Class 10-A"
    private String section; // e.g., "A", "B", "C"
    private String classTeacherId;
    private String classTeacherName;
    private int academicYear;
    private int studentCount;
    private String createdAt;

    // Default constructor for Firebase
    public SchoolClass() {}

    public SchoolClass(String name, String section, int academicYear) {
        this.name = name;
        this.section = section;
        this.academicYear = academicYear;
        this.createdAt = String.valueOf(System.currentTimeMillis());
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }

    public String getClassTeacherId() { return classTeacherId; }
    public void setClassTeacherId(String classTeacherId) { this.classTeacherId = classTeacherId; }

    public String getClassTeacherName() { return classTeacherName; }
    public void setClassTeacherName(String classTeacherName) { this.classTeacherName = classTeacherName; }

    public int getAcademicYear() { return academicYear; }
    public void setAcademicYear(int academicYear) { this.academicYear = academicYear; }

    public int getStudentCount() { return studentCount; }
    public void setStudentCount(int studentCount) { this.studentCount = studentCount; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getFullName() {
        return name + (section != null && !section.isEmpty() ? " - " + section : "");
    }
}

