# Sequence Diagram - Email Monitoring & Real-Time Alert Workflow

```mermaid
sequenceDiagram
    autonumber
    actor Student
    participant SystemTray
    participant EmailMonitorService
    participant ImportantSenderDao
    participant IMAPServer
    participant EmailNotificationDao
    participant ToastNotification

    EmailMonitorService->>EmailMonitorService: Scheduled 1-Min Poll Timer Triggered
    EmailMonitorService->>ImportantSenderDao: getSendersByUserId(userId)
    ImportantSenderDao-->>EmailMonitorService: Return List of Important Senders

    alt Live IMAP Sync Enabled
        EmailMonitorService->>IMAPServer: Connect & Fetch UNSEEN Inbox Messages
        IMAPServer-->>EmailMonitorService: Return Messages List
    else Simulator / Demo Mode
        EmailMonitorService->>EmailMonitorService: Generate Mock Important Email
    end

    loop For each Inbox Message
        EmailMonitorService->>EmailMonitorService: Extract Sender Email & Subject
        EmailMonitorService->>EmailMonitorService: Match against Important Senders List

        alt Match Found! (e.g. Placement Cell / Exam Branch)
            EmailMonitorService->>EmailNotificationDao: addNotification(EmailNotification)
            EmailNotificationDao-->>EmailMonitorService: Success (ID Generated)

            EmailMonitorService->>ToastNotification: showToast(Title, Preview, Priority)
            ToastNotification-->>Student: Display Floating Bottom-Right Toast Window
            EmailMonitorService->>SystemTray: displayNotification() & Play Chime Sound
            SystemTray-->>Student: Audio Tone & Balloon Tip Played
        end
    end

    opt Student Clicks Notification Toast
        Student->>ToastNotification: Mouse Click
        ToastNotification->>EmailMonitorService: Run OnClick Callback
        EmailMonitorService->>Student: Bring MainFrame & Notification History to Front
    end
```
