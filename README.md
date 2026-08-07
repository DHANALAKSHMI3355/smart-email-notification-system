# Smart Email & Message Notification System

> **Enterprise Student Desktop Application** built with Java 17+, Swing (FlatLaf), JDBC, JavaMail API, and MySQL/H2 Database using strict **MVC Architecture**.

---

## 🌟 Overview
College students frequently miss critical announcements regarding placement drives, examination datesheets, project reviews, and training bootcamps amidst high email volume. **Smart Email & Message Notification System** provides real-time desktop toast popups, audio chimes, task reminder alerts, and a Pomodoro Focus assistant to help students stay on top of important communications.

---

## 🚀 Key Modules & Features

### 1. User Authentication Module
- User Registration, Login, Forgot Password (Security Question recovery), Change Password, Session Context, BCrypt Password Hashing.

### 2. Important Sender Management Module
- Whitelist senders by categories: `Faculty`, `College`, `Placement Cell`, `Examination Branch`, `Training Department`, `Personal`.
- Add, Edit, Delete, and View sender configurations.

### 3. Email Monitoring Module
- Background service polling inbox every 1 minute using **JavaMail API** (IMAP).
- Compares incoming messages against Important Senders.
- Fires real-time **Desktop Toast Alerts**, **System Tray Notifications**, and **Audio Chimes**.
- Built-in **Simulated Email Generator** for instant offline testing.

### 4. Desktop Notification Module
- Modern dark-themed Toast Notification window with priority color coding (`HIGH`, `MEDIUM`, `LOW`).
- System Tray integration with balloon tips and quick actions.
- Click notification to jump directly to details.

### 5. Notification History Module
- Full search functionality by subject/sender.
- Filter by Category, Date, or Read/Unread Status.
- Mark as Read and Delete options.

### 6. Task Reminder Module
- Manage tasks with titles, descriptions, due dates, and priorities.
- Background scheduler checks upcoming task deadlines and triggers desktop reminders.

### 7. Focus Assistant Module
- **Pomodoro Timer** (25 min study / 5 min break) with smooth custom progress ring rendering (`CircularProgress`).
- Tracks daily study targets (e.g., 120 mins) and logs study sessions to database.

### 8. Dashboard Module
- Metric summary cards (Total Notifications, Today's Alerts, Pending Tasks, Completed Tasks, Total Study Time).
- Live 7-Day **Productivity Visual Bar Graph** drawn using Java `Graphics2D`.

### 9. Reports Module
- Generate Daily, Weekly, and Monthly executive analytics reports.
- **PDF Export** using Apache PDFBox.

---

## 📂 Project Architecture

```
smart-email-notification-system/
├── pom.xml
├── database.sql
├── README.md
├── INSTALLATION.md
├── docs/
│   ├── UML_CLASS_DIAGRAM.md
│   ├── USE_CASE_DIAGRAM.md
│   ├── SEQUENCE_DIAGRAM.md
│   ├── ER_DIAGRAM.md
│   └── PROJECT_REPORT.md
└── src/main/java/com/smartemail/
    ├── Main.java
    ├── model/         # User, ImportantSender, EmailNotification, TaskItem, StudySession
    ├── database/      # DatabaseConnection, DatabaseInitializer
    ├── dao/           # UserDao, ImportantSenderDao, EmailNotificationDao, TaskDao, StudySessionDao
    ├── utility/       # PasswordUtil, ThemeManager, AppLogger
    ├── service/       # AuthService, EmailMonitorService, NotificationSoundService, SystemTrayManager, TaskReminderService, FocusTimerService, ReportGeneratorService
    ├── controller/    # AuthController, SenderController, NotificationController, TaskController, FocusController, ReportController
    └── view/          # MainFrame, Dialogs, ToastNotification, Panels, Custom Components
```

---

## 💻 Tech Stack
- **Language**: Java 17+
- **GUI Framework**: Java Swing + FlatLaf Modern Theme
- **Database**: MySQL 8.0+ / Embedded H2 Database Fallback
- **Connectivity**: JDBC (PreparedStatement, Connection Pooling)
- **Email Protocol**: JavaMail API / Jakarta Mail (IMAP)
- **PDF Generator**: Apache PDFBox 3.0
- **Build Tool**: Apache Maven

---

## 🔧 Building & Running
See [INSTALLATION.md](file:///C:/Users/DELL/.gemini/antigravity/scratch/smart-email-notification-system/INSTALLATION.md) for detailed setup commands.

```bash
mvn clean compile
mvn exec:java
```
