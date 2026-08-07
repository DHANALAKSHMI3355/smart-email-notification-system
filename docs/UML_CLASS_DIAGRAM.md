# UML Class Diagram - Smart Email & Message Notification System

```mermaid
classDiagram
    namespace Model {
        class User {
            +int userId
            +String fullName
            +String email
            +String password
            +String securityQuestion
            +String securityAnswer
            +Timestamp createdAt
        }
        class ImportantSender {
            +int senderId
            +int userId
            +String senderEmail
            +String senderName
            +String category
            +Timestamp createdAt
        }
        class EmailNotification {
            +int notificationId
            +int userId
            +String senderEmail
            +String senderName
            +String subject
            +Timestamp receivedTime
            +String priority
            +String status
            +String category
            +String messagePreview
        }
        class TaskItem {
            +int taskId
            +int userId
            +String title
            +String description
            +Timestamp dueDate
            +String priority
            +String status
        }
        class StudySession {
            +int sessionId
            +int userId
            +Date sessionDate
            +int durationMinutes
            +boolean completed
        }
    }

    namespace DAO {
        class UserDao {
            +registerUser(User) boolean
            +authenticateUser(String, String) User
            +updatePassword(int, String) boolean
        }
        class ImportantSenderDao {
            +addSender(ImportantSender) boolean
            +getSendersByUserId(int) List~ImportantSender~
            +deleteSender(int, int) boolean
        }
        class EmailNotificationDao {
            +addNotification(EmailNotification) boolean
            +getNotifications(int, String, String, String) List~EmailNotification~
            +markAsRead(int, int) boolean
        }
        class TaskDao {
            +addTask(TaskItem) boolean
            +getTasksByUserId(int) List~TaskItem~
            +updateTask(TaskItem) boolean
        }
        class StudySessionDao {
            +logSession(StudySession) boolean
            +getTotalStudyMinutes(int) int
            +getLast7DaysStudyMinutes(int) Map~String, Integer~
        }
    }

    namespace Service {
        class AuthService {
            +login(String, String) boolean
            +register(String, String, String, String, String) boolean
            +getCurrentUser() User
        }
        class EmailMonitorService {
            +startMonitoring(int, Runnable) void
            +pollLiveInbox(int) void
            +simulateIncomingImportantEmail(int) void
        }
        class FocusTimerService {
            +startWorkSession() void
            +startBreakSession() void
            +pauseTimer() void
        }
        class ReportGeneratorService {
            +generatePdfReport(int, String, File) File
        }
    }

    namespace View {
        class MainFrame {
            +showCard(String) void
            +startBackgroundServices() void
        }
        class ToastNotification {
            +showToast(String, String, String, String, Runnable) void
        }
    }

    UserDao ..> User
    ImportantSenderDao ..> ImportantSender
    EmailNotificationDao ..> EmailNotification
    TaskDao ..> TaskItem
    StudySessionDao ..> StudySession

    AuthService --> UserDao
    EmailMonitorService --> ImportantSenderDao
    EmailMonitorService --> EmailNotificationDao
    EmailMonitorService ..> ToastNotification
    MainFrame --> AuthService
    MainFrame --> EmailMonitorService
    MainFrame --> FocusTimerService
```
