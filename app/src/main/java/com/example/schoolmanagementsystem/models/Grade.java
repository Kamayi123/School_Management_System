package com.example.schoolmanagementsystem.models;

import java.io.Serializable;

/**
 * Grade model class representing student grades
 */
public class Grade implements Serializable {

    private String id;
    private String studentId;
    private String studentName;
    private String subjectId;
    private String subjectName;
    private String classId;
    private String examType; // "midterm", "final", "quiz", "assignment"
    private String examName;
    private int marksObtained;
    private int totalMarks;
    private String grade; // "A", "B", "C", "D", "F"
    private double percentage;
    private String teacherId;
    private String createdAt;
    private String academicYear;
    private String term;

    // Default constructor for Firebase
    public Grade() {}

    public Grade(String studentId, String subjectId, String examType,
                 int marksObtained, int totalMarks) {
        this.studentId = studentId;
        this.subjectId = subjectId;
        this.examType = examType;
        this.marksObtained = marksObtained;
        this.totalMarks = totalMarks;
        this.percentage = (marksObtained * 100.0) / totalMarks;
        this.grade = calculateGrade(this.percentage);
        this.createdAt = String.valueOf(System.currentTimeMillis());
    }

    private String calculateGrade(double percentage) {
        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B";
        if (percentage >= 60) return "C";
        if (percentage >= 50) return "D";
        return "F";
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getSubjectId() { return subjectId; }
    public void setSubjectId(String subjectId) { this.subjectId = subjectId; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public String getClassId() { return classId; }
    public void setClassId(String classId) { this.classId = classId; }

    public String getExamType() { return examType; }
    public void setExamType(String examType) { this.examType = examType; }

    public String getExamName() { return examName; }
    public void setExamName(String examName) { this.examName = examName; }

    public int getMarksObtained() { return marksObtained; }
    public void setMarksObtained(int marksObtained) {
        this.marksObtained = marksObtained;
        if (this.totalMarks > 0) {
            this.percentage = (marksObtained * 100.0) / this.totalMarks;
            this.grade = calculateGrade(this.percentage);
        }
    }

    public int getTotalMarks() { return totalMarks; }
    public void setTotalMarks(int totalMarks) {
        this.totalMarks = totalMarks;
        if (totalMarks > 0) {
            this.percentage = (this.marksObtained * 100.0) / totalMarks;
            this.grade = calculateGrade(this.percentage);
        }
    }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public double getPercentage() { return percentage; }
    public void setPercentage(double percentage) { this.percentage = percentage; }

    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }
}

