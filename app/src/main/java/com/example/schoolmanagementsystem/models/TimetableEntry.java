package com.example.schoolmanagementsystem.models;

import java.io.Serializable;

/**
 * Timetable entry model class
 */
public class TimetableEntry implements Serializable {

    private String id;
    private String classId;
    private String subjectId;
    private String subjectName;
    private String teacherId;
    private String teacherName;
    private String dayOfWeek; // "monday", "tuesday", etc.
    private String startTime;
    private String endTime;
    private String room;
    private int period; // Period number (1, 2, 3, etc.)

    // Default constructor for Firebase
    public TimetableEntry() {}

    public TimetableEntry(String classId, String subjectId, String teacherId,
                          String dayOfWeek, String startTime, String endTime, int period) {
        this.classId = classId;
        this.subjectId = subjectId;
        this.teacherId = teacherId;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.period = period;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getClassId() { return classId; }
    public void setClassId(String classId) { this.classId = classId; }

    public String getSubjectId() { return subjectId; }
    public void setSubjectId(String subjectId) { this.subjectId = subjectId; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }

    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }

    public String getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }

    public int getPeriod() { return period; }
    public void setPeriod(int period) { this.period = period; }

    public String getTimeSlot() {
        return startTime + " - " + endTime;
    }
}

