-- ====================================================================
-- Hostel Complaint Management System - Database Schema & Seed Data
-- Database: hostel_complaint_db
-- Compatible with MySQL 8.0+
-- ====================================================================

DROP DATABASE IF EXISTS hostel_complaint_db;
CREATE DATABASE hostel_complaint_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hostel_complaint_db;

-- --------------------------------------------------------------------
-- 1. Students Table
-- --------------------------------------------------------------------
CREATE TABLE students (
    student_id VARCHAR(50) NOT NULL PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    mobile VARCHAR(15) NOT NULL,
    branch VARCHAR(50) NOT NULL,
    year VARCHAR(20) NOT NULL,
    hostel_name VARCHAR(50) NOT NULL,
    hostel_block VARCHAR(20) NOT NULL,
    room_number VARCHAR(20) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    password_salt VARCHAR(255) NOT NULL,
    status ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_student_email (email),
    INDEX idx_student_block (hostel_block),
    INDEX idx_student_status (status)
) ENGINE=InnoDB;

-- --------------------------------------------------------------------
-- 2. Admins Table
-- --------------------------------------------------------------------
CREATE TABLE admins (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    mobile VARCHAR(15),
    role VARCHAR(50) NOT NULL DEFAULT 'CHIEF_WARDEN',
    password_hash VARCHAR(255) NOT NULL,
    password_salt VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_admin_username (username)
) ENGINE=InnoDB;

-- --------------------------------------------------------------------
-- 3. Complaints Table
-- --------------------------------------------------------------------
CREATE TABLE complaints (
    complaint_id VARCHAR(50) NOT NULL PRIMARY KEY,
    student_id VARCHAR(50) NOT NULL,
    title VARCHAR(150) NOT NULL,
    category VARCHAR(60) NOT NULL,
    description TEXT NOT NULL,
    hostel_block VARCHAR(20) NOT NULL,
    room_number VARCHAR(20) NOT NULL,
    priority ENUM('Low', 'Medium', 'High', 'Urgent') NOT NULL DEFAULT 'Medium',
    status ENUM('PENDING', 'UNDER REVIEW', 'IN PROGRESS', 'RESOLVED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    evidence_image VARCHAR(255) NULL,
    admin_remarks TEXT NULL,
    resolution_details TEXT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_complaint_student
        FOREIGN KEY (student_id) REFERENCES students(student_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_complaint_student (student_id),
    INDEX idx_complaint_status (status),
    INDEX idx_complaint_category (category),
    INDEX idx_complaint_priority (priority),
    INDEX idx_complaint_created_at (created_at)
) ENGINE=InnoDB;

-- --------------------------------------------------------------------
-- 4. Complaint Status History Table
-- --------------------------------------------------------------------
CREATE TABLE complaint_status_history (
    history_id INT AUTO_INCREMENT PRIMARY KEY,
    complaint_id VARCHAR(50) NOT NULL,
    old_status VARCHAR(30) NULL,
    new_status VARCHAR(30) NOT NULL,
    remarks TEXT NULL,
    updated_by VARCHAR(100) NOT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_history_complaint
        FOREIGN KEY (complaint_id) REFERENCES complaints(complaint_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    INDEX idx_history_complaint (complaint_id),
    INDEX idx_history_updated_at (updated_at)
) ENGINE=InnoDB;

-- --------------------------------------------------------------------
-- 5. Notifications Table
-- --------------------------------------------------------------------
CREATE TABLE notifications (
    notification_id INT AUTO_INCREMENT PRIMARY KEY,
    recipient_type ENUM('STUDENT', 'ADMIN') NOT NULL,
    recipient_id VARCHAR(50) NULL,
    complaint_id VARCHAR(50) NULL,
    title VARCHAR(150) NOT NULL,
    message TEXT NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_notif_recipient (recipient_type, recipient_id, is_read),
    INDEX idx_notif_created_at (created_at)
) ENGINE=InnoDB;

-- --------------------------------------------------------------------
-- 6. Feedback Table
-- --------------------------------------------------------------------
CREATE TABLE feedback (
    feedback_id INT AUTO_INCREMENT PRIMARY KEY,
    complaint_id VARCHAR(50) NOT NULL UNIQUE,
    student_id VARCHAR(50) NOT NULL,
    rating INT NOT NULL CHECK (rating >= 1 AND rating <= 5),
    feedback_message TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_feedback_complaint
        FOREIGN KEY (complaint_id) REFERENCES complaints(complaint_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_feedback_student
        FOREIGN KEY (student_id) REFERENCES students(student_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_feedback_student (student_id),
    INDEX idx_feedback_rating (rating)
) ENGINE=InnoDB;

-- ====================================================================
-- SEED DATA FOR TESTING & EVALUATION
-- ====================================================================

-- Default Admin: admin / admin123
INSERT INTO admins (username, full_name, email, mobile, role, password_hash, password_salt)
VALUES (
    'admin',
    'Dr. S. K. Verma',
    'warden@college.edu',
    '9876543210',
    'CHIEF_WARDEN',
    '5811497734a9a1cffce9c83115ce7075757a25293994b5e8f649a838d1cd6df3',
    'adf2e922257b79fb0a05223bf0b55bad'
);

-- Default Student: STU2024001 / student123
INSERT INTO students (student_id, full_name, email, mobile, branch, year, hostel_name, hostel_block, room_number, password_hash, password_salt, status)
VALUES (
    'STU2024001',
    'Rahul Sharma',
    'rahul.sharma@college.edu',
    '9876543211',
    'Computer Science',
    '3rd Year',
    'Aryabhata Hostel',
    'Block-A',
    '204',
    'ddeec66af13bd72710c2a4b3c3db95f54829602be1e53d89dd7dd1e1b5205841',
    'daf81c2860b5c6ba70b578e9fa8b1621',
    'ACTIVE'
);

-- Second Student: STU2024002 / student123
INSERT INTO students (student_id, full_name, email, mobile, branch, year, hostel_name, hostel_block, room_number, password_hash, password_salt, status)
VALUES (
    'STU2024002',
    'Priya Patel',
    'priya.patel@college.edu',
    '9876543212',
    'Information Technology',
    '2nd Year',
    'Sarojini Hostel',
    'Block-B',
    '108',
    'ddeec66af13bd72710c2a4b3c3db95f54829602be1e53d89dd7dd1e1b5205841',
    'daf81c2860b5c6ba70b578e9fa8b1621',
    'ACTIVE'
);

-- Sample Complaint 1: RESOLVED (with feedback)
INSERT INTO complaints (complaint_id, student_id, title, category, description, hostel_block, room_number, priority, status, evidence_image, admin_remarks, resolution_details, created_at, updated_at)
VALUES (
    'CMP-20261025-0001',
    'STU2024001',
    'Ceiling fan making squeaking noise',
    'Electricity Problem',
    'The ceiling fan regulator and motor is vibrating heavily and making a loud grinding sound at speed 3 and above.',
    'Block-A',
    '204',
    'Medium',
    'RESOLVED',
    NULL,
    'Electrician assigned on Oct 26.',
    'Replaced motor ball bearing and capacitor. Fan tested at all 5 speeds successfully.',
    '2026-10-25 10:15:00',
    '2026-10-26 16:30:00'
);

INSERT INTO complaint_status_history (complaint_id, old_status, new_status, remarks, updated_by, updated_at)
VALUES 
    ('CMP-20261025-0001', NULL, 'PENDING', 'Complaint submitted by student', 'Rahul Sharma (STU2024001)', '2026-10-25 10:15:00'),
    ('CMP-20261025-0001', 'PENDING', 'IN PROGRESS', 'Electrician team dispatched', 'Admin - Dr. S. K. Verma', '2026-10-25 14:00:00'),
    ('CMP-20261025-0001', 'IN PROGRESS', 'RESOLVED', 'Bearing replaced and verified', 'Admin - Dr. S. K. Verma', '2026-10-26 16:30:00');

INSERT INTO feedback (complaint_id, student_id, rating, feedback_message, created_at)
VALUES (
    'CMP-20261025-0001',
    'STU2024001',
    5,
    'The electrician arrived on the same day and repaired the fan cleanly. Highly satisfied with the prompt response!',
    '2026-10-26 18:00:00'
);

-- Sample Complaint 2: IN PROGRESS
INSERT INTO complaints (complaint_id, student_id, title, category, description, hostel_block, room_number, priority, status, evidence_image, admin_remarks, resolution_details, created_at, updated_at)
VALUES (
    'CMP-20261028-0002',
    'STU2024001',
    'Water leakage in corridor washroom tap',
    'Water Supply Problem',
    'Tap #2 in the 2nd floor west-wing washroom is continuously leaking and wasting clean water.',
    'Block-A',
    '204',
    'High',
    'IN PROGRESS',
    NULL,
    'Plumbing contractor informed. Valve procurement in progress.',
    NULL,
    '2026-10-28 09:00:00',
    '2026-10-28 11:30:00'
);

INSERT INTO complaint_status_history (complaint_id, old_status, new_status, remarks, updated_by, updated_at)
VALUES 
    ('CMP-20261028-0002', NULL, 'PENDING', 'Complaint submitted by student', 'Rahul Sharma (STU2024001)', '2026-10-28 09:00:00'),
    ('CMP-20261028-0002', 'PENDING', 'UNDER REVIEW', 'Warden inspected the spot', 'Admin - Dr. S. K. Verma', '2026-10-28 10:00:00'),
    ('CMP-20261028-0002', 'UNDER REVIEW', 'IN PROGRESS', 'Plumber assigned, awaiting valve replacement', 'Admin - Dr. S. K. Verma', '2026-10-28 11:30:00');

-- Sample Complaint 3: PENDING
INSERT INTO complaints (complaint_id, student_id, title, category, description, hostel_block, room_number, priority, status, evidence_image, admin_remarks, resolution_details, created_at, updated_at)
VALUES (
    'CMP-20261101-0003',
    'STU2024002',
    'Wi-Fi router dead in Block-B 1st floor corridor',
    'Internet / Wi-Fi Problem',
    'The access point outside room 108 shows no power LED since yesterday evening. No Wi-Fi signal in entire wing.',
    'Block-B',
    '108',
    'Urgent',
    'PENDING',
    NULL,
    NULL,
    NULL,
    '2026-11-01 20:45:00',
    '2026-11-01 20:45:00'
);

INSERT INTO complaint_status_history (complaint_id, old_status, new_status, remarks, updated_by, updated_at)
VALUES 
    ('CMP-20261101-0003', NULL, 'PENDING', 'Complaint submitted by student', 'Priya Patel (STU2024002)', '2026-11-01 20:45:00');

-- Notifications
INSERT INTO notifications (recipient_type, recipient_id, complaint_id, title, message, is_read, created_at)
VALUES
    ('STUDENT', 'STU2024001', 'CMP-20261025-0001', 'Complaint Resolved', 'Your complaint CMP-20261025-0001 has been resolved. Please provide your valuable feedback.', 1, '2026-10-26 16:30:00'),
    ('STUDENT', 'STU2024001', 'CMP-20261028-0002', 'Status Updated: IN PROGRESS', 'Your complaint CMP-20261028-0002 is now IN PROGRESS. Plumber assigned.', 0, '2026-10-28 11:30:00'),
    ('ADMIN', NULL, 'CMP-20261101-0003', 'New Complaint Submitted', 'Student Priya Patel submitted urgent complaint: Wi-Fi router dead in Block-B.', 0, '2026-11-01 20:45:00');

