package com.example.schoolmanagementsystem.models;

import java.io.Serializable;
import java.util.List;

/**
 * Assignment model class
 */
public class Assignment implements Serializable {

    private String id;
    private String title;
    private String description;
    private String subjectId;
    private String subjectName;
    private String classId;
    private String teacherId;
    private String teacherName;
    private String dueDate;
    private String createdAt;
    private int totalMarks;
    private List<String> attachmentUrls;
    private boolean isActive;

    // Default constructor for Firebase
    public Assignment() {}

    public Assignment(String title, String description, String subjectId,
                      String classId, String teacherId, String dueDate, int totalMarks) {
        this.title = title;
        this.description = description;
        this.subjectId = subjectId;
        this.classId = classId;
        this.teacherId = teacherId;
        this.dueDate = dueDate;
        this.totalMarks = totalMarks;
        this.createdAt = String.valueOf(System.currentTimeMillis());
        this.isActive = true;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getSubjectId() { return subjectId; }
    public void setSubjectId(String subjectId) { this.subjectId = subjectId; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public String getClassId() { return classId; }
    public void setClassId(String classId) { this.classId = classId; }

    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }

    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public int getTotalMarks() { return totalMarks; }
    public void setTotalMarks(int totalMarks) { this.totalMarks = totalMarks; }

    public List<String> getAttachmentUrls() { return attachmentUrls; }
    public void setAttachmentUrls(List<String> attachmentUrls) { this.attachmentUrls = attachmentUrls; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}

