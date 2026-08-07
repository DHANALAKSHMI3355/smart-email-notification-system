package com.smartemail.database;

import java.sql.Connection;
import java.sql.Statement;
import com.smartemail.utility.AppLogger;
import com.smartemail.utility.PasswordUtil;

public class DatabaseInitializer {

    public static void initialize() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            AppLogger.info("Initializing Database schema (" + DatabaseConnection.getDbType() + " mode)...");

            // 1. Users table
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users (
                    user_id INT PRIMARY KEY AUTO_INCREMENT,
                    full_name VARCHAR(100) NOT NULL,
                    email VARCHAR(100) NOT NULL UNIQUE,
                    password VARCHAR(255) NOT NULL,
                    security_question VARCHAR(255) DEFAULT 'What is your college roll number?',
                    security_answer VARCHAR(255) DEFAULT '12345',
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
            """);

            // 2. Important Senders table
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS important_senders (
                    sender_id INT PRIMARY KEY AUTO_INCREMENT,
                    user_id INT,
                    sender_email VARCHAR(255) NOT NULL,
                    sender_name VARCHAR(100) NOT NULL,
                    category VARCHAR(50) NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
                );
            """);

            // 3. Email Notifications table
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS email_notifications (
                    notification_id INT PRIMARY KEY AUTO_INCREMENT,
                    user_id INT,
                    sender_email VARCHAR(255) NOT NULL,
                    sender_name VARCHAR(100) NOT NULL,
                    subject VARCHAR(255) NOT NULL,
                    received_time TIMESTAMP NOT NULL,
                    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
                    status VARCHAR(20) NOT NULL DEFAULT 'UNREAD',
                    category VARCHAR(50) DEFAULT 'General',
                    message_preview TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
                );
            """);

            // 4. Tasks table
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS tasks (
                    task_id INT PRIMARY KEY AUTO_INCREMENT,
                    user_id INT,
                    title VARCHAR(255) NOT NULL,
                    description TEXT,
                    due_date TIMESTAMP NOT NULL,
                    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
                    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
                );
            """);

            // 5. Study Sessions table
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS study_sessions (
                    session_id INT PRIMARY KEY AUTO_INCREMENT,
                    user_id INT,
                    session_date DATE NOT NULL,
                    duration_minutes INT NOT NULL,
                    completed BOOLEAN DEFAULT TRUE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
                );
            """);

            // Insert default seed user if table is empty
            seedDefaultData(conn);

            AppLogger.info("Database schema initialized successfully.");

        } catch (Exception e) {
            AppLogger.error("Failed to initialize database schema: " + e.getMessage(), e);
        }
    }

    private static void seedDefaultData(Connection conn) {
        try (Statement stmt = conn.createStatement()) {
            var rs = stmt.executeQuery("SELECT COUNT(*) FROM users");
            if (rs.next() && rs.getInt(1) == 0) {
                String defaultPass = PasswordUtil.hashPassword("password123");
                stmt.executeUpdate(String.format(
                    "INSERT INTO users (user_id, full_name, email, password, security_question, security_answer) VALUES (1, 'Alex Student', 'student@college.edu', '%s', 'What is your college roll number?', 'CS2026')",
                    defaultPass
                ));

                stmt.executeUpdate("""
                    INSERT INTO important_senders (user_id, sender_email, sender_name, category) VALUES
                    (1, 'placements@college.edu', 'Placement Cell Team', 'Placement Cell'),
                    (1, 'examcell@college.edu', 'Controller of Examinations', 'Examination Branch'),
                    (1, 'hod.cs@college.edu', 'HOD Computer Science', 'Faculty'),
                    (1, 'dean.academics@college.edu', 'Dean Academic Affairs', 'College'),
                    (1, 'training@college.edu', 'Skill & Training Department', 'Training Department');
                """);

                stmt.executeUpdate("""
                    INSERT INTO email_notifications (user_id, sender_email, sender_name, subject, received_time, priority, status, category, message_preview) VALUES
                    (1, 'placements@college.edu', 'Placement Cell Team', 'TCS Recruitment Drive 2026 - Registration Open', CURRENT_TIMESTAMP, 'HIGH', 'UNREAD', 'Placement Cell', 'Eligible candidates from CSE/IT are requested to register on the portal before Friday.'),
                    (1, 'examcell@college.edu', 'Controller of Examinations', 'End Semester Examination Schedule Released', CURRENT_TIMESTAMP, 'HIGH', 'UNREAD', 'Examination Branch', 'The tentative date sheet for 6th semester exams has been uploaded to the student portal.'),
                    (1, 'hod.cs@college.edu', 'HOD Computer Science', 'Project Review Phase 2 Schedule', CURRENT_TIMESTAMP, 'MEDIUM', 'READ', 'Faculty', 'Phase 2 presentations will commence from Monday 10:00 AM onwards in Lab 3.'),
                    (1, 'training@college.edu', 'Skill & Training Department', 'AWS Cloud Certification Bootcamp Workshop', CURRENT_TIMESTAMP, 'LOW', 'READ', 'Training Department', 'Free registration for AWS Cloud Practitioner bootcamp for final year students.');
                """);

                stmt.executeUpdate("""
                    INSERT INTO tasks (user_id, title, description, due_date, priority, status) VALUES
                    (1, 'Submit TCS Placement Resume', 'Upload updated resume in PDF format to college placement portal', CURRENT_TIMESTAMP, 'HIGH', 'PENDING'),
                    (1, 'Prepare Project Phase 2 Slides', 'Prepare 10 slides covering architecture and database design', CURRENT_TIMESTAMP, 'HIGH', 'PENDING'),
                    (1, 'Revise Operating Systems Unit 3', 'Cover Process Synchronization and Semaphores', CURRENT_TIMESTAMP, 'MEDIUM', 'PENDING'),
                    (1, 'Register for AWS Certification', 'Fill out the Google form sent by Training department', CURRENT_TIMESTAMP, 'LOW', 'COMPLETED');
                """);

                stmt.executeUpdate("""
                    INSERT INTO study_sessions (user_id, session_date, duration_minutes, completed) VALUES
                    (1, CURRENT_DATE, 45, TRUE),
                    (1, CURRENT_DATE, 25, TRUE);
                """);

                AppLogger.info("Sample seed data populated into database.");
            }
        } catch (Exception e) {
            AppLogger.warn("Seed data insertion notice: " + e.getMessage());
        }
    }
}
