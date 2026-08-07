# Installation & Setup Guide: Smart Email & Message Notification System

## Prerequisites
- **Java Development Kit (JDK)**: Version 17 or higher (`java -version`)
- **Apache Maven**: Version 3.8+ (`mvn -version`)
- **MySQL Database Server** (Optional for production setup; embedded H2 database works out-of-the-box!)

---

## Quick Start (Zero-Config Mode with Embedded H2)
The application includes an embedded **H2 Database** mode. You can build and run it immediately without setting up MySQL!

```bash
# 1. Navigate to the project folder
cd smart-email-notification-system

# 2. Build the project with Maven
mvn clean compile

# 3. Run the application
mvn exec:java
```

---

## Production MySQL Setup Guide

If you wish to connect to a live MySQL server:

### Step 1: Create MySQL Database & Tables
1. Start your MySQL Server (e.g., via MySQL Workbench, Command Line, or XAMPP).
2. Execute the provided SQL script:
   ```bash
   mysql -u root -p < database.sql
   ```
   *(This creates database `smart_email_db`, all required tables, foreign keys, and populates default demo data).*

### Step 2: Configure Application Connection
Edit `src/main/resources/application.properties`:
```properties
# Change db.type from H2 to MYSQL
db.type=MYSQL

# Update MySQL Credentials
db.mysql.url=jdbc:mysql://localhost:3306/smart_email_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.mysql.user=root
db.mysql.password=your_mysql_password
```

### Step 3: Run Application
```bash
mvn exec:java
```

---

## Default Login Credentials
- **Email**: `student@college.edu`
- **Password**: `password123`
- **Security Answer**: `CS2026`

---

## Enabling Gmail Live IMAP Monitoring
1. Log in to your Gmail Account settings -> Security.
2. Ensure **2-Step Verification** is turned ON.
3. Search for **App Passwords** and generate a new password for "Smart Email System".
4. In the app, navigate to **Email Monitoring** screen:
   - Check **Enable Live IMAP Polling**.
   - Enter your Gmail Address and generated 16-character App Password.
   - Click **Save Configuration**.
