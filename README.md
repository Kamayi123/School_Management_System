# School Management System - Android App

A comprehensive Android school management application built with **Java** that connects students, teachers, and administrators in one platform.

## Features

### User Authentication & Roles
- Firebase Authentication with email/password
- Three user types: **Student**, **Teacher**, **Admin**
- Role-based dashboard access
- Profile setup with photo upload

### Student Module
- View class timetable/schedule
- Check assignments with deadlines
- View grades and academic progress
- Access learning materials (PDFs, videos)
- School event calendar
- Attendance tracker

### Teacher Module
- Post assignments with attachments
- Record grades for students
- Mark attendance (QR code ready)
- Share study materials
- Send announcements to classes

### Admin Module
- User account management
- Class and subject allocation
- System analytics dashboard
- Push notification sender

## Technical Specifications

- **Language:** Java (Android SDK)
- **Minimum SDK:** API 24 (Android 7.0)
- **Architecture:** MVC pattern with ViewBinding
- **Database:** Firebase Firestore
- **UI:** Material Design Components
- **Libraries:**
  - Firebase Auth, Firestore, Storage
  - RecyclerView for lists
  - Glide for image loading
  - MPAndroidChart for progress graphs
  - ZXing for QR codes
  - CircleImageView for profile pictures

## Setup Instructions

### 1. Firebase Configuration

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create a new project or use an existing one
3. Add an Android app with package name: `com.example.schoolmanagementsystem`
4. Download the `google-services.json` file
5. Place it in the `app/` directory

### 2. Enable Firebase Services

In Firebase Console, enable:
- **Authentication** → Email/Password sign-in method
- **Cloud Firestore** → Create database in test mode
- **Storage** → Set up storage for file uploads

### 3. Firestore Security Rules (Development)

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

### 4. Build and Run

1. Open project in Android Studio
2. Sync Gradle files
3. Run on device or emulator (API 24+)

## Project Structure

```
app/src/main/java/com/example/schoolmanagementsystem/
├── MainActivity.java          # Entry point
├── DashboardActivity.java     # Main hub
├── auth/
│   ├── LoginActivity.java
│   └── RegisterActivity.java
├── fragments/
│   ├── StudentDashboardFragment.java
│   ├── TeacherDashboardFragment.java
│   ├── AdminDashboardFragment.java
│   ├── TimetableFragment.java
│   ├── AssignmentsFragment.java
│   ├── GradesFragment.java
│   ├── AttendanceFragment.java
│   ├── MaterialsFragment.java
│   ├── CalendarFragment.java
│   ├── AnnouncementsFragment.java
│   └── ProfileFragment.java
├── adapters/
│   ├── AssignmentAdapter.java
│   ├── GradeAdapter.java
│   ├── TimetableAdapter.java
│   ├── AttendanceAdapter.java
│   ├── AnnouncementAdapter.java
│   ├── MaterialAdapter.java
│   └── EventAdapter.java
├── models/
│   ├── User.java
│   ├── Assignment.java
│   ├── Grade.java
│   ├── Attendance.java
│   ├── TimetableEntry.java
│   ├── SchoolClass.java
│   ├── Subject.java
│   ├── Announcement.java
│   ├── Event.java
│   └── StudyMaterial.java
└── utils/
    ├── FirebaseHelper.java
    ├── PreferenceManager.java
    └── DateUtils.java
```

## Color Scheme

- **Primary:** #1E88E5 (School Blue)
- **Primary Dark:** #1565C0
- **Accent:** #FF6F00

## Future Enhancements

- [ ] QR code-based attendance scanning
- [ ] Push notifications for deadlines
- [ ] Offline mode with local caching
- [ ] Dark theme support
- [ ] Parent portal
- [ ] Chat/messaging system
- [ ] Exam schedule with reminders
- [ ] Grade prediction algorithm

## License

This project is for educational purposes.

## Support

For issues or questions, please create an issue in the repository.

