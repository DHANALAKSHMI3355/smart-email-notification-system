-- ============================================================================
-- Smart Email & Message Notification System Database Schema
-- Database Target: MySQL 8.0+
-- Description: Complete DDL script with tables, relationships, foreign keys, and seed data.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS smart_email_db;
USE smart_email_db;

-- 1. Users Table
CREATE TABLE IF NOT EXISTS users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    security_question VARCHAR(255) DEFAULT 'What is your college roll number?',
    security_answer VARCHAR(255) DEFAULT '12345',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Important Senders Table
CREATE TABLE IF NOT EXISTS important_senders (
    sender_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    sender_email VARCHAR(255) NOT NULL,
    sender_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_sender (user_id, sender_email)
);

-- 3. Email Notifications Table
CREATE TABLE IF NOT EXISTS email_notifications (
    notification_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    sender_email VARCHAR(255) NOT NULL,
    sender_name VARCHAR(100) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    received_time DATETIME NOT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    status VARCHAR(20) NOT NULL DEFAULT 'UNREAD',
    category VARCHAR(50) DEFAULT 'General',
    message_preview TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 4. Tasks Table
CREATE TABLE IF NOT EXISTS tasks (
    task_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    due_date DATETIME NOT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 5. Study Sessions Table (Focus Assistant)
CREATE TABLE IF NOT EXISTS study_sessions (
    session_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    session_date DATE NOT NULL,
    duration_minutes INT NOT NULL,
    completed BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ============================================================================
-- SAMPLE SEED DATA
-- ============================================================================

-- Default Demo Student User (Password: password123 hashed via BCrypt or plain fallback)
INSERT INTO users (user_id, full_name, email, password, security_question, security_answer) VALUES
(1, 'Alex Student', 'student@college.edu', '$2a$10$7zB3L8Jc.h2jZk3p5K.0u.G5qZgqKq/L7zK.8X8Y8Z8W8V8U8T8S', 'What is your college roll number?', 'CS2026')
ON DUPLICATE KEY UPDATE user_id=user_id;

-- Sample Important Senders
INSERT INTO important_senders (user_id, sender_email, sender_name, category) VALUES
(1, 'placements@college.edu', 'Placement Cell Team', 'Placement Cell'),
(1, 'examcell@college.edu', 'Controller of Examinations', 'Examination Branch'),
(1, 'hod.cs@college.edu', 'HOD Computer Science', 'Faculty'),
(1, 'dean.academics@college.edu', 'Dean Academic Affairs', 'College'),
(1, 'training@college.edu', 'Skill & Training Department', 'Training Department')
ON DUPLICATE KEY UPDATE sender_id=sender_id;

-- Sample Email Notifications
INSERT INTO email_notifications (user_id, sender_email, sender_name, subject, received_time, priority, status, category, message_preview) VALUES
(1, 'placements@college.edu', 'Placement Cell Team', 'TCS Recruitment Drive 2026 - Registration Open', NOW() - INTERVAL 2 HOUR, 'HIGH', 'UNREAD', 'Placement Cell', 'Eligible candidates from CSE/IT are requested to register on the portal before Friday.'),
(1, 'examcell@college.edu', 'Controller of Examinations', 'End Semester Examination Schedule Released', NOW() - INTERVAL 5 HOUR, 'HIGH', 'UNREAD', 'Examination Branch', 'The tentative date sheet for 6th semester exams has been uploaded to the student portal.'),
(1, 'hod.cs@college.edu', 'HOD Computer Science', 'Project Review Phase 2 Schedule', NOW() - INTERVAL 1 DAY, 'MEDIUM', 'READ', 'Faculty', 'Phase 2 presentations will commence from Monday 10:00 AM onwards in Lab 3.'),
(1, 'training@college.edu', 'Skill & Training Department', 'AWS Cloud Certification Bootcamp Workshop', NOW() - INTERVAL 2 DAY, 'LOW', 'READ', 'Training Department', 'Free registration for AWS Cloud Practitioner bootcamp for final year students.')
ON DUPLICATE KEY UPDATE notification_id=notification_id;

-- Sample Tasks
INSERT INTO tasks (user_id, title, description, due_date, priority, status) VALUES
(1, 'Submit TCS Placement Resume', 'Upload updated resume in PDF format to college placement portal', NOW() + INTERVAL 1 DAY, 'HIGH', 'PENDING'),
(1, 'Prepare Project Phase 2 Slides', 'Prepare 10 slides covering architecture and database design', NOW() + INTERVAL 2 DAY, 'HIGH', 'PENDING'),
(1, 'Revise Operating Systems Unit 3', 'Cover Process Synchronization and Semaphores', NOW() + INTERVAL 3 DAY, 'MEDIUM', 'PENDING'),
(1, 'Register for AWS Certification', 'Fill out the Google form sent by Training department', NOW() - INTERVAL 1 DAY, 'LOW', 'COMPLETED')
ON DUPLICATE KEY UPDATE task_id=task_id;

-- Sample Study Sessions
INSERT INTO study_sessions (user_id, session_date, duration_minutes, completed) VALUES
(1, CURRENT_DATE - INTERVAL 4 DAY, 50, TRUE),
(1, CURRENT_DATE - INTERVAL 3 DAY, 75, TRUE),
(1, CURRENT_DATE - INTERVAL 2 DAY, 120, TRUE),
(1, CURRENT_DATE - INTERVAL 1 DAY, 90, TRUE),
(1, CURRENT_DATE, 45, TRUE)
ON DUPLICATE KEY UPDATE session_id=session_id;
