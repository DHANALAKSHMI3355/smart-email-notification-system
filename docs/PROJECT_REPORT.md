# Comprehensive Project Report: Smart Email & Message Notification System

## 1. Abstract
College students frequently miss high-priority communications regarding recruitment drives, exam timetables, project reviews, and training bootcamps amidst overwhelming inbox volume. The **Smart Email & Message Notification System** is an enterprise-grade Java desktop application designed to solve this problem by continuously monitoring student email inboxes via JavaMail API, filtering emails against user-defined important senders (Faculty, Placement Cell, Examination Branch, Training Department), firing custom desktop toast and audio alerts, and organizing tasks and study habits with a built-in Pomodoro Focus Assistant.

## 2. Key Modules & Technical Specifications

| Module | Architectural Role | Technical Implementation |
|---|---|---|
| **User Authentication** | Security Context | BCrypt Hashing, Session State, Security Question Password Reset |
| **Important Senders** | Rule Filtering Engine | Categorized Whitelist (`Faculty`, `Placement Cell`, `Examination Branch`, etc.) |
| **Email Monitoring** | Background Service | JavaMail IMAP Reader, 1-Min Scheduled Executor Poller, Priority Synthesizer |
| **Desktop Notifications** | UX Alert System | SystemTray Integration, Custom Floating Toast Window, Audio Tone Synthesizer |
| **Notification History** | Audit Log | Dynamic Filtering, Search Query Matching, Mark as Read, History Deletion |
| **Task Reminder** | Task Scheduling | Background Deadline Auditor, Priority Tagging, Alarm Trigger |
| **Focus Assistant** | Productivity Engine | Pomodoro Timer, Progress Ring UI, Daily Target Tracker, Session Logger |
| **Dashboard** | Visual Analytics | Metric Cards, Custom `Graphics2D` Weekly Productivity Visual Bar Graph |
| **Reports** | Analytics Export | Daily/Weekly/Monthly Summary Reports, Apache PDFBox PDF Export |
| **Database Layer** | Data Persistence | JDBC Abstraction with MySQL Schema & Embedded H2 Auto-Fallback |

## 3. System Design & Architectural Patterns
The application follows strict **Model-View-Controller (MVC)** design patterns:
- **Model**: Encapsulates entity data (`User`, `ImportantSender`, `EmailNotification`, `TaskItem`, `StudySession`).
- **DAO**: Decouples SQL queries (`PreparedStatement`, `ResultSet` mapping) from business logic.
- **Service**: Implements multi-threaded background workers, JavaMail synchronization, timer loops, and PDF rendering.
- **Controller**: Acts as mediator between view events and service/DAO invocations.
- **View**: Built with Java Swing and **FlatLaf**, delivering dark mode glassmorphism, responsive navigation, and custom graphics rendering.

## 4. Verification & Testing Outcomes
1. **Zero-Config Launch**: Automatically starts with embedded H2 database when MySQL is unconfigured.
2. **Email Monitoring & Alert Verification**: Simulated and live IMAP email polls successfully trigger toast popups, synthesized audio chimes, and update history tables in under 1 second.
3. **Productivity Analytics**: Pomodoro sessions accurately log study minutes and update the interactive 7-day visual graph.
4. **PDF Generation**: Verified PDF output formatting with clean headers, executive metrics, and sanitized text encoding.
