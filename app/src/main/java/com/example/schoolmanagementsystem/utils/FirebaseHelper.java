package com.example.schoolmanagementsystem.utils;

import com.example.schoolmanagementsystem.models.Announcement;
import com.example.schoolmanagementsystem.models.Assignment;
import com.example.schoolmanagementsystem.models.Attendance;
import com.example.schoolmanagementsystem.models.Event;
import com.example.schoolmanagementsystem.models.Grade;
import com.example.schoolmanagementsystem.models.SchoolClass;
import com.example.schoolmanagementsystem.models.StudyMaterial;
import com.example.schoolmanagementsystem.models.Subject;
import com.example.schoolmanagementsystem.models.TimetableEntry;
import com.example.schoolmanagementsystem.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

/**
 * Firebase Helper class - Handles all Firebase operations
 */
public class FirebaseHelper {

    private static FirebaseHelper instance;
    private final FirebaseFirestore db;
    private final FirebaseAuth auth;

    // Collection names
    public static final String USERS_COLLECTION = "users";
    public static final String CLASSES_COLLECTION = "classes";
    public static final String SUBJECTS_COLLECTION = "subjects";
    public static final String ASSIGNMENTS_COLLECTION = "assignments";
    public static final String GRADES_COLLECTION = "grades";
    public static final String ATTENDANCE_COLLECTION = "attendance";
    public static final String TIMETABLE_COLLECTION = "timetable";
    public static final String ANNOUNCEMENTS_COLLECTION = "announcements";
    public static final String EVENTS_COLLECTION = "events";
    public static final String MATERIALS_COLLECTION = "materials";

    private FirebaseHelper() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }

    public static synchronized FirebaseHelper getInstance() {
        if (instance == null) {
            instance = new FirebaseHelper();
        }
        return instance;
    }

    public FirebaseFirestore getDb() {
        return db;
    }

    public FirebaseAuth getAuth() {
        return auth;
    }

    public String getCurrentUserId() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    // ==================== USER OPERATIONS ====================

    public void saveUser(User user, OnCompleteListener<Void> listener) {
        db.collection(USERS_COLLECTION)
                .document(user.getId())
                .set(user)
                .addOnSuccessListener(aVoid -> listener.onSuccess(null))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void getUser(String userId, OnCompleteListener<User> listener) {
        db.collection(USERS_COLLECTION)
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    User user = documentSnapshot.toObject(User.class);
                    listener.onSuccess(user);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void getCurrentUser(OnCompleteListener<User> listener) {
        String userId = getCurrentUserId();
        if (userId != null) {
            getUser(userId, listener);
        } else {
            listener.onError("User not logged in");
        }
    }

    public void updateUser(User user, OnCompleteListener<Void> listener) {
        user.setUpdatedAt(String.valueOf(System.currentTimeMillis()));
        db.collection(USERS_COLLECTION)
                .document(user.getId())
                .set(user)
                .addOnSuccessListener(aVoid -> listener.onSuccess(null))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void getUsersByRole(String role, OnCompleteListener<List<User>> listener) {
        db.collection(USERS_COLLECTION)
                .whereEqualTo("role", role)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<User> users = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        User user = doc.toObject(User.class);
                        if (user != null) users.add(user);
                    }
                    listener.onSuccess(users);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void getStudentsByClass(String classId, OnCompleteListener<List<User>> listener) {
        db.collection(USERS_COLLECTION)
                .whereEqualTo("role", "student")
                .whereEqualTo("classId", classId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<User> users = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        User user = doc.toObject(User.class);
                        if (user != null) users.add(user);
                    }
                    listener.onSuccess(users);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    // ==================== CLASS OPERATIONS ====================

    public void saveClass(SchoolClass schoolClass, OnCompleteListener<String> listener) {
        DocumentReference docRef = db.collection(CLASSES_COLLECTION).document();
        schoolClass.setId(docRef.getId());
        docRef.set(schoolClass)
                .addOnSuccessListener(aVoid -> listener.onSuccess(schoolClass.getId()))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void getAllClasses(OnCompleteListener<List<SchoolClass>> listener) {
        db.collection(CLASSES_COLLECTION)
                .orderBy("name")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<SchoolClass> classes = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        SchoolClass schoolClass = doc.toObject(SchoolClass.class);
                        if (schoolClass != null) classes.add(schoolClass);
                    }
                    listener.onSuccess(classes);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    // ==================== SUBJECT OPERATIONS ====================

    public void saveSubject(Subject subject, OnCompleteListener<String> listener) {
        DocumentReference docRef = db.collection(SUBJECTS_COLLECTION).document();
        subject.setId(docRef.getId());
        docRef.set(subject)
                .addOnSuccessListener(aVoid -> listener.onSuccess(subject.getId()))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void getAllSubjects(OnCompleteListener<List<Subject>> listener) {
        db.collection(SUBJECTS_COLLECTION)
                .orderBy("name")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Subject> subjects = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Subject subject = doc.toObject(Subject.class);
                        if (subject != null) subjects.add(subject);
                    }
                    listener.onSuccess(subjects);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    // ==================== ASSIGNMENT OPERATIONS ====================

    public void saveAssignment(Assignment assignment, OnCompleteListener<String> listener) {
        DocumentReference docRef = db.collection(ASSIGNMENTS_COLLECTION).document();
        assignment.setId(docRef.getId());
        docRef.set(assignment)
                .addOnSuccessListener(aVoid -> listener.onSuccess(assignment.getId()))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void getAssignmentsByClass(String classId, OnCompleteListener<List<Assignment>> listener) {
        db.collection(ASSIGNMENTS_COLLECTION)
                .whereEqualTo("classId", classId)
                .whereEqualTo("active", true)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Assignment> assignments = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Assignment assignment = doc.toObject(Assignment.class);
                        if (assignment != null) assignments.add(assignment);
                    }
                    listener.onSuccess(assignments);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void getAssignmentsByTeacher(String teacherId, OnCompleteListener<List<Assignment>> listener) {
        db.collection(ASSIGNMENTS_COLLECTION)
                .whereEqualTo("teacherId", teacherId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Assignment> assignments = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Assignment assignment = doc.toObject(Assignment.class);
                        if (assignment != null) assignments.add(assignment);
                    }
                    listener.onSuccess(assignments);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    // ==================== GRADE OPERATIONS ====================

    public void saveGrade(Grade grade, OnCompleteListener<String> listener) {
        DocumentReference docRef = db.collection(GRADES_COLLECTION).document();
        grade.setId(docRef.getId());
        docRef.set(grade)
                .addOnSuccessListener(aVoid -> listener.onSuccess(grade.getId()))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void getGradesByStudent(String studentId, OnCompleteListener<List<Grade>> listener) {
        db.collection(GRADES_COLLECTION)
                .whereEqualTo("studentId", studentId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Grade> grades = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Grade grade = doc.toObject(Grade.class);
                        if (grade != null) grades.add(grade);
                    }
                    listener.onSuccess(grades);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void getGradesByClass(String classId, OnCompleteListener<List<Grade>> listener) {
        db.collection(GRADES_COLLECTION)
                .whereEqualTo("classId", classId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Grade> grades = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Grade grade = doc.toObject(Grade.class);
                        if (grade != null) grades.add(grade);
                    }
                    listener.onSuccess(grades);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    // ==================== ATTENDANCE OPERATIONS ====================

    public void saveAttendance(Attendance attendance, OnCompleteListener<String> listener) {
        DocumentReference docRef = db.collection(ATTENDANCE_COLLECTION).document();
        attendance.setId(docRef.getId());
        docRef.set(attendance)
                .addOnSuccessListener(aVoid -> listener.onSuccess(attendance.getId()))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void getAttendanceByStudent(String studentId, OnCompleteListener<List<Attendance>> listener) {
        db.collection(ATTENDANCE_COLLECTION)
                .whereEqualTo("studentId", studentId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Attendance> attendanceList = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Attendance attendance = doc.toObject(Attendance.class);
                        if (attendance != null) attendanceList.add(attendance);
                    }
                    listener.onSuccess(attendanceList);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void getAttendanceByClassAndDate(String classId, String date,
                                            OnCompleteListener<List<Attendance>> listener) {
        db.collection(ATTENDANCE_COLLECTION)
                .whereEqualTo("classId", classId)
                .whereEqualTo("date", date)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Attendance> attendanceList = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Attendance attendance = doc.toObject(Attendance.class);
                        if (attendance != null) attendanceList.add(attendance);
                    }
                    listener.onSuccess(attendanceList);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    // ==================== TIMETABLE OPERATIONS ====================

    public void saveTimetableEntry(TimetableEntry entry, OnCompleteListener<String> listener) {
        DocumentReference docRef = db.collection(TIMETABLE_COLLECTION).document();
        entry.setId(docRef.getId());
        docRef.set(entry)
                .addOnSuccessListener(aVoid -> listener.onSuccess(entry.getId()))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void getTimetableByClass(String classId, OnCompleteListener<List<TimetableEntry>> listener) {
        db.collection(TIMETABLE_COLLECTION)
                .whereEqualTo("classId", classId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<TimetableEntry> timetable = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        TimetableEntry entry = doc.toObject(TimetableEntry.class);
                        if (entry != null) timetable.add(entry);
                    }
                    listener.onSuccess(timetable);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void getTimetableByTeacher(String teacherId, OnCompleteListener<List<TimetableEntry>> listener) {
        db.collection(TIMETABLE_COLLECTION)
                .whereEqualTo("teacherId", teacherId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<TimetableEntry> timetable = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        TimetableEntry entry = doc.toObject(TimetableEntry.class);
                        if (entry != null) timetable.add(entry);
                    }
                    listener.onSuccess(timetable);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    // ==================== ANNOUNCEMENT OPERATIONS ====================

    public void saveAnnouncement(Announcement announcement, OnCompleteListener<String> listener) {
        DocumentReference docRef = db.collection(ANNOUNCEMENTS_COLLECTION).document();
        announcement.setId(docRef.getId());
        docRef.set(announcement)
                .addOnSuccessListener(aVoid -> listener.onSuccess(announcement.getId()))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void getAnnouncements(OnCompleteListener<List<Announcement>> listener) {
        db.collection(ANNOUNCEMENTS_COLLECTION)
                .limit(50)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Announcement> announcements = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Announcement announcement = doc.toObject(Announcement.class);
                        if (announcement != null) announcements.add(announcement);
                    }
                    listener.onSuccess(announcements);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    // ==================== EVENT OPERATIONS ====================

    public void saveEvent(Event event, OnCompleteListener<String> listener) {
        DocumentReference docRef = db.collection(EVENTS_COLLECTION).document();
        event.setId(docRef.getId());
        docRef.set(event)
                .addOnSuccessListener(aVoid -> listener.onSuccess(event.getId()))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void getEvents(OnCompleteListener<List<Event>> listener) {
        db.collection(EVENTS_COLLECTION)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Event> events = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Event event = doc.toObject(Event.class);
                        if (event != null) events.add(event);
                    }
                    listener.onSuccess(events);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    // ==================== STUDY MATERIAL OPERATIONS ====================

    public void saveMaterial(StudyMaterial material, OnCompleteListener<String> listener) {
        DocumentReference docRef = db.collection(MATERIALS_COLLECTION).document();
        material.setId(docRef.getId());
        docRef.set(material)
                .addOnSuccessListener(aVoid -> listener.onSuccess(material.getId()))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void getMaterialsByClass(String classId, OnCompleteListener<List<StudyMaterial>> listener) {
        db.collection(MATERIALS_COLLECTION)
                .whereEqualTo("classId", classId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<StudyMaterial> materials = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        StudyMaterial material = doc.toObject(StudyMaterial.class);
                        if (material != null) materials.add(material);
                    }
                    listener.onSuccess(materials);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void getMaterialsBySubject(String subjectId, OnCompleteListener<List<StudyMaterial>> listener) {
        db.collection(MATERIALS_COLLECTION)
                .whereEqualTo("subjectId", subjectId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<StudyMaterial> materials = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        StudyMaterial material = doc.toObject(StudyMaterial.class);
                        if (material != null) materials.add(material);
                    }
                    listener.onSuccess(materials);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    // ==================== DELETE OPERATIONS ====================

    public void deleteDocument(String collection, String documentId,
                               OnCompleteListener<Void> listener) {
        db.collection(collection)
                .document(documentId)
                .delete()
                .addOnSuccessListener(aVoid -> listener.onSuccess(null))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    // ==================== CALLBACK INTERFACE ====================

    public interface OnCompleteListener<T> {
        void onSuccess(T result);
        void onError(String error);
    }
}

