package com.example.schoolmanagementsystem.models;

import java.io.Serializable;

/**
 * Attendance model class
 */
public class Attendance implements Serializable {

    private String id;
    private String studentId;
    private String studentName;
    private String classId;
    private String date;
    private String status; // "present", "absent", "late", "excused"
    private String markedBy; // Teacher ID
    private String markedAt;
    private String remarks;
    private String qrCode; // For QR-based attendance

    // Default constructor for Firebase
    public Attendance() {}

    public Attendance(String studentId, String classId, String date, String status, String markedBy) {
        this.studentId = studentId;
        this.classId = classId;
        this.date = date;
        this.status = status;
        this.markedBy = markedBy;
        this.markedAt = String.valueOf(System.currentTimeMillis());
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getClassId() { return classId; }
    public void setClassId(String classId) { this.classId = classId; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMarkedBy() { return markedBy; }
    public void setMarkedBy(String markedBy) { this.markedBy = markedBy; }

    public String getMarkedAt() { return markedAt; }
    public void setMarkedAt(String markedAt) { this.markedAt = markedAt; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getQrCode() { return qrCode; }
    public void setQrCode(String qrCode) { this.qrCode = qrCode; }

    // Helper methods
    public boolean isPresent() { return "present".equals(status); }
    public boolean isAbsent() { return "absent".equals(status); }
    public boolean isLate() { return "late".equals(status); }
    public boolean isExcused() { return "excused".equals(status); }
}

