# Use Case Diagram - Smart Email & Message Notification System

```mermaid
graph TD
    User((Student User))
    System((Smart Email System))
    IMAP((Gmail IMAP Server))

    subgraph Authentication
        UC1[Register Account]
        UC2[Login System]
        UC3[Reset / Change Password]
    end

    subgraph Sender Management
        UC4[Add Important Sender]
        UC5[Categorize Senders]
        UC6[Edit / Delete Senders]
    end

    subgraph Email Monitoring & Alerting
        UC7[Poll IMAP Inbox]
        UC8[Match Important Senders]
        UC9[Trigger Toast & Audio Alert]
        UC10[Filter & Search History]
    end

    subgraph Task & Focus Assistant
        UC11[Create & Track Tasks]
        UC12[Receive Task Deadline Reminders]
        UC13[Run Pomodoro Focus Timer]
        UC14[View Productivity Statistics]
    end

    subgraph Reporting
        UC15[Generate & Export PDF Reports]
    end

    User --> UC1
    User --> UC2
    User --> UC3
    User --> UC4
    User --> UC5
    User --> UC6
    User --> UC10
    User --> UC11
    User --> UC12
    User --> UC13
    User --> UC14
    User --> UC15

    IMAP --> UC7
    UC7 --> UC8
    UC8 --> UC9
```
