# Entity-Relationship (ER) Diagram - Smart Email Database

```mermaid
erDiagram
    users ||--o{ important_senders : "defines"
    users ||--o{ email_notifications : "receives"
    users ||--o{ tasks : "creates"
    users ||--o{ study_sessions : "logs"

    users {
        int user_id PK
        string full_name
        string email UK
        string password
        string security_question
        string security_answer
        timestamp created_at
    }

    important_senders {
        int sender_id PK
        int user_id FK
        string sender_email
        string sender_name
        string category
        timestamp created_at
    }

    email_notifications {
        int notification_id PK
        int user_id FK
        string sender_email
        string sender_name
        string subject
        datetime received_time
        string priority
        string status
        string category
        text message_preview
    }

    tasks {
        int task_id PK
        int user_id FK
        string title
        text description
        datetime due_date
        string priority
        string status
    }

    study_sessions {
        int session_id PK
        int user_id FK
        date session_date
        int duration_minutes
        boolean completed
    }
```
