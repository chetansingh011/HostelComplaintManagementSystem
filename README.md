# Hostel Complaint Management System (HCMS)

> **Tagline:** *"Your Complaint, Our Responsibility"*  
> **Course / Project Type:** B.Tech Non-Syllabus Project (NSP) / Core Java Enterprise Desktop Application  
> **Architecture:** Desktop-Based Client Application with Swing, JDBC, and MySQL 8.0  
> **Compatibility:** Java 17+ (Tested on Java 17 to Java 26), MySQL 8.0+

---

## 📌 1. Project Overview

The **Hostel Complaint Management System (HCMS)** is a comprehensive, production-grade desktop application engineered to digitize, streamline, and audit grievance handling in college residential hostels. 

Historically, hostel grievances (electrical breakdowns, water leakage, Wi-Fi outages, sanitation, and furniture damage) were reported manually on paper registers or verbally to security guards. This resulted in lost complaints, lack of accountability, no status visibility for students, and no analytical records for college administration.

**HCMS resolves these challenges by providing:**
1. **Self-Service Student Grievance Portal:** Students register accounts, lodge grievances across 10 distinct categories, upload optional photographic evidence, and track repair progression through a live visual timeline.
2. **Administrative Warden Command Center:** Wardens inspect grievances, adjust priority ratings, assign repair teams, record official investigation remarks, and enforce documented resolutions before closing issues.
3. **Audit History & Feedback Loop:** Every status change is archived in an immutable history log, students receive in-app notifications, and 5-star student ratings measure service quality.

---

## 🛠️ 2. Technology Stack

| Component | Technology | Specification / Standard |
| :--- | :--- | :--- |
| **Language** | Java (Core Java) | Java 17 / 21 / 26 LTS Compatible |
| **GUI Framework** | Java Swing & AWT | Modern custom components, CardLayout, Java 2D Graphics |
| **Database** | MySQL 8.0 | InnoDB engine, UTF8MB4 charset, strict referential integrity |
| **Connectivity** | JDBC | `mysql-connector-j-8.3.0.jar` with `PreparedStatement` |
| **Security** | PBKDF2WithHmacSHA256 | 65,536 iterations, 256-bit key length, 16-byte cryptographically secure salt |
| **IDE Support** | VS Code, IntelliJ IDEA, NetBeans | Native project layout, Ant/Batch execution ready |

---

## 🎨 3. Design System & UI/UX Standards

The application uses a contemporary, clean aesthetic tailored for institutional management:
- **Primary:** Dark Navy Blue (`#1E293B`, `#0F172A`)
- **Secondary / Cards:** Pure White (`#FFFFFF`) with subtle borders (`#E2E8F0`)
- **Accent:** Teal / Sky Blue (`#0D9488`, `#0284C7`)
- **Background:** Light Slate Grey (`#F8FAFC`)
- **Status Indicator Badges:**
  - ⏳ **PENDING:** Amber / Orange (`#D97706`)
  - 🔍 **UNDER REVIEW:** Purple (`#7C3AED`)
  - ⚙️ **IN PROGRESS:** Vibrant Blue (`#2563EB`)
  - ✅ **RESOLVED:** Emerald Green (`#16A34A`)
  - ❌ **REJECTED:** Crimson Red (`#DC2626`)
- **Custom Java 2D Components:**
  - Visual Step-Progress Timeline: Circular milestone nodes with progress tracking.
  - Interactive Analytics Bar Chart: Visualizing grievance breakdown by category.
  - Rounded Buttons & Pill Badges: Anti-aliased rendering with smooth hover states.

---

## 📂 4. Project Directory Structure

```
HostelComplaintManagementSystem/
│
├── src/
│   └── hostelcomplaint/
│       ├── Main.java                      # Application entrypoint & Look-and-Feel init
│       ├── DBConnection.java              # Thread-safe JDBC connection manager
│       ├── PasswordUtil.java              # PBKDF2 HMAC-SHA256 password security
│       ├── Utility.java                   # Color palette, UI helpers, Badges & CSV export
│       ├── Student.java                   # Student domain model
│       ├── Admin.java                     # Admin/Warden domain model
│       ├── Complaint.java                 # Complaint entity model
│       ├── ComplaintStatusHistory.java    # Audit trail entity
│       ├── Notification.java              # In-app notification model
│       ├── Feedback.java                  # Student rating & feedback model
│       ├── LoginFrame.java                # Multi-role authentication window
│       ├── RegisterFrame.java             # Student account registration with validations
│       ├── StudentDashboard.java          # Student portal with sidebar & stats
│       ├── SubmitComplaint.java           # Grievance lodgment form with photo upload
│       ├── ComplaintTracking.java         # Dedicated tracker with visual timeline
│       ├── AdminDashboard.java            # Warden command console with 7 metric cards & charts
│       ├── ComplaintManagement.java       # Grievance processing, status updater & dialogs
│       ├── StudentManagement.java         # Resident directory & account activation
│       ├── NotificationPanel.java         # Notification center (Student & Admin)
│       ├── FeedbackPanel.java             # 5-star rating submission & review
│       ├── ReportPanel.java               # Analytical reports with CSV & print export
│       ├── ProfilePanel.java              # Student profile management
│       └── AppTestSuite.java              # 10-point integration test runner & screenshots
│
├── database/
│   └── database.sql                       # Complete MySQL schema, constraints & seed data
│
├── config/
│   ├── db.properties                      # Active database credentials
│   └── db.properties.example              # Configuration template
│
├── screenshots/                           # High-resolution rendered UI screens
│   ├── 01_login_student_portal.png
│   ├── 02_student_registration.png
│   ├── 03_student_dashboard_overview.png
│   ├── 04_submit_complaint_view.png
│   ├── 05_complaint_tracking_timeline.png
│   ├── 06_student_feedback.png
│   ├── 07_admin_dashboard_overview.png
│   ├── 08_admin_student_directory.png
│   ├── 09_admin_complaint_management.png
│   └── 10_admin_reports_analytics.png
│
├── uploads/                               # Photographic evidence storage
├── lib/
│   └── mysql-connector-j.jar              # MySQL Connector/J 8.3.0 JDBC Driver
├── run.bat                                # 1-Click Windows Application Launcher
├── test.bat                               # 1-Click Automated Test Runner
├── README.md                              # Comprehensive Documentation
└── .gitignore                             # Git configuration
```

---

## 🗄️ 5. Database Architecture & Schema Design

Database Name: `hostel_complaint_db`

### Entity Relationship Diagram (ERD)

```
       +-----------------------+                    +-----------------------------+
       |        students       | 1                * |          complaints         |
       +-----------------------+--------------------+-----------------------------+
       | PK student_id (VCH50) |                    | PK complaint_id   (VCH50)   |
       |    full_name   (VCH100|                    | FK student_id     (VCH50)   |
       |    email       (VCH100|                    |    title          (VCH150)  |
       |    mobile      (VCH15)|                    |    category       (VCH60)   |
       |    hostel_block(VCH20)|                    |    priority       (ENUM)    |
       |    room_number (VCH20)|                    |    status         (ENUM)    |
       |    password_hash      |                    |    evidence_image (VCH255)  |
       |    password_salt      |                    |    admin_remarks  (TEXT)    |
       |    status      (ENUM) |                    |    resolution_dtls(TEXT)    |
       +-----------+-----------+                    +--------------+--------------+
                   | 1                                             | 1
                   |                                               |
                   |                                               | *
       +-----------v-----------+                    +--------------v--------------+
       |        feedback       | 1                * |   complaint_status_history  |
       +-----------------------+                    +-----------------------------+
       | PK feedback_id  (INT) |                    | PK history_id     (INT)     |
       | FK complaint_id (VCH) |<-------------------| FK complaint_id   (VCH50)   |
       | FK student_id   (VCH) |                    |    old_status     (VCH30)   |
       |    rating       (INT) |                    |    new_status     (VCH30)   |
       |    feedback_msg (TEXT)|                    |    remarks        (TEXT)    |
       +-----------------------+                    |    updated_by     (VCH100)  |
                                                    +-----------------------------+
       +-----------------------+                    +-----------------------------+
       |         admins        |                    |        notifications        |
       +-----------------------+                    +-----------------------------+
       | PK admin_id     (INT) |                    | PK notification_id (INT)    |
       |    username    (VCH50)|                    |    recipient_type  (ENUM)   |
       |    full_name   (VCH100|                    |    recipient_id    (VCH50)  |
       |    role        (VCH50)|                    |    complaint_id    (VCH50)  |
       |    password_hash      |                    |    title           (VCH150) |
       +-----------------------+                    |    message         (TEXT)   |
                                                    |    is_read         (BOOLEAN)|
                                                    +-----------------------------+
```

### Key Relational Constraints & Rules:
1. **Referential Integrity:** Complaints reference `students(student_id)` via foreign key with `ON DELETE RESTRICT`. A student with logged complaints cannot be deleted.
2. **Duplicate Prevention:** The `feedback` table enforces a `UNIQUE(complaint_id)` constraint, preventing duplicate feedback submissions for the same grievance.
3. **Auditing:** Every status modification creates an immutable entry in `complaint_status_history`.

---

## 🔒 6. Security & Validation Architecture

1. **PBKDF2 Password Hashing:** 
   Passwords are never stored in plaintext. They are salted using `SecureRandom` (16 bytes) and hashed via `PBKDF2WithHmacSHA256` with 65,536 iterations.
2. **PreparedStatement Enforcement:** 
   100% of database queries use parameterized `PreparedStatement` to render SQL Injection impossible.
3. **Strict Validation Pipeline:**
   - Email regex: `^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$`
   - Mobile: Exactly 10 digits (`^[0-9]{10}$`).
   - Passwords: Minimum 6 characters with confirmation check.
   - Evidence file upload: Restricted to JPG, JPEG, PNG, GIF with 5 MB maximum size limit.
4. **Mandatory Resolution Policy:** 
   The application blocks administrators from marking a complaint as `RESOLVED` without entering concrete resolution details. Rejection requires explanatory remarks.
5. **Tenant Isolation:** 
   Students can only access grievances and notifications mapped to their own `student_id`.

---

## 🚀 7. Installation & Quick Setup Guide

### Prerequisites
- **Java Development Kit (JDK):** Version 17 or higher (JDK 17, 21, or 26).
- **MySQL Server:** Version 8.0 or higher.

### Step 1: Clone or Open the Project
Open terminal or command prompt in the project root:
```bash
cd c:\Users\Samyak jain\OneDrive\Desktop\HostelComplaintManagementSystem
```

### Step 2: Initialize the Database
Open **MySQL Workbench** or command line, and execute `database/database.sql`:
```bash
mysql -u root -p < database/database.sql
```
*(If your root account has no password, simply omit `-p`)*

This script creates the database `hostel_complaint_db`, builds all 6 tables, defines all foreign keys, and inserts seed accounts.

### Step 3: Configure Database Credentials
Edit `config/db.properties` with your local MySQL credentials:
```properties
db.url=jdbc:mysql://localhost:3306/hostel_complaint_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=root
db.password=your_mysql_password
uploads.dir=uploads
```

---

## 💻 8. Compiling & Running the Application

### Option A: Using the 1-Click Windows Batch File (Easiest)
Simply double-click or run:
```bash
run.bat
```

### Option B: Compiling and Running from Terminal / Command Prompt
```bash
# Compile all source files
javac -cp "lib/mysql-connector-j.jar;bin" -d bin src/hostelcomplaint/*.java

# Run the application
java -cp "bin;lib/mysql-connector-j.jar" hostelcomplaint.Main
```

### Option C: Running in VS Code
1. Open the `HostelComplaintManagementSystem` folder in VS Code.
2. Make sure the "Extension Pack for Java" is installed.
3. Add `lib/mysql-connector-j.jar` to **Referenced Libraries** in the Java Projects tab.
4. Open `src/hostelcomplaint/Main.java` and click **Run**.

### Option D: Running in IntelliJ IDEA / NetBeans
1. Open as an existing Java Project.
2. Under **Project Structure -> Libraries**, add `lib/mysql-connector-j.jar`.
3. Set `hostelcomplaint.Main` as the Main Class and click **Run**.

---

## 🔑 9. Default Login Credentials (Pre-Configured)

### A. Hostel Warden / Admin Account
- **Username:** `admin` (or Email: `warden@college.edu`)
- **Password:** `admin123`
- **Role:** Chief Hostel Warden

### B. Sample Student Accounts
| Account | Student ID | Email | Password | Residence |
| :--- | :--- | :--- | :--- | :--- |
| **Student 1** | `STU2024001` | `rahul.sharma@college.edu` | `student123` | Aryabhata Hostel, Block-A, Room 204 |
| **Student 2** | `STU2024002` | `priya.patel@college.edu` | `student123` | Sarojini Hostel, Block-B, Room 108 |

*You can also click **"Create an Account"** on the login screen to register any new student.*

---

## 🧪 10. Automated Integration Testing Report

The system includes an automated test harness (`AppTestSuite.java` / `test.bat`) that verifies all 10 core workflows against the live database:

```
========================================================================
HOSTEL COMPLAINT MANAGEMENT SYSTEM - AUTOMATED INTEGRATION TEST SUITE
========================================================================

[PASS] TEST 1: Student Registration & Authentication 
       -> Student STU_TEST_001 registered and PBKDF2 hash verified successfully.

[PASS] TEST 2: Authentication Security Check 
       -> Incorrect password properly rejected by PBKDF2 verification.

[PASS] TEST 3: Complaint Submission Persistence 
       -> Complaint CMP-20261102-7384 saved with status PENDING and priority High.

[PASS] TEST 4: Admin View Lodged Grievance 
       -> Admin successfully retrieved complaint CMP-20261102-7384 lodged by Aakash Verma.

[PASS] TEST 5: Admin Update Status to IN PROGRESS 
       -> Status updated and student notification dispatched for CMP-20261102-7384.

[PASS] TEST 6: Student Verification of Updated Status 
       -> Student inspected complaint CMP-20261102-7384 and confirmed status is IN PROGRESS.

[PASS] TEST 7: Admin Resolve Complaint with Mandatory Details 
       -> Complaint resolved with documented repair description.

[PASS] TEST 8: Student Feedback Submission 
       -> 5-star feedback and comments recorded successfully for CMP-20261102-7384.

[PASS] TEST 9: Dashboard Statistical Telemetry 
       -> Telemetry accurate: Student (Total: 1, Resolved: 1), Admin Global (Total: 4, Resolved: 2).

[PASS] TEST 10: Multi-Tenant Data Isolation & Access Restriction 
       -> Strict tenant isolation confirmed: Student STU2024002 cannot access complaints of STU_TEST_001.

------------------------------------------------------------------------
TEST RESULTS SUMMARY: 10 PASSED, 0 FAILED (100% SUCCESS RATE).
------------------------------------------------------------------------
```

To re-run this automated test suite at any time:
```bash
test.bat
```

---

## 📸 11. Application Screenshots Gallery

| Screen | File Location | Key Capabilities Displayed |
| :--- | :--- | :--- |
| **1. Student & Admin Login** | `screenshots/01_login_student_portal.png` | Dual-mode portal toggle, branded left wing, show-password toggle |
| **2. Student Registration** | `screenshots/02_student_registration.png` | 11-field form, branch & year selection, real-time input validations |
| **3. Student Dashboard** | `screenshots/03_student_dashboard_overview.png` | 4 metric cards, unread alerts badge, recent grievances table with badges |
| **4. Grievance Lodgment** | `screenshots/04_submit_complaint_view.png` | 10 categories, priority selection, photographic evidence upload (max 5MB) |
| **5. Live Progress Tracker** | `screenshots/05_complaint_tracking_timeline.png` | Custom Java 2D stepper timeline, audit history table, resolution remarks |
| **6. Student 5-Star Feedback** | `screenshots/06_student_feedback.png` | Interactive star selector, resolved grievance dropdown, comment entry |
| **7. Warden Admin Dashboard** | `screenshots/07_admin_dashboard_overview.png` | 7 operational metric cards, Java 2D category breakdown bar chart, inflow table |
| **8. Resident Student Directory** | `screenshots/08_admin_student_directory.png` | Search by ID/Name, block filters, profile summary dialog, status toggle |
| **9. Complaint Operations** | `screenshots/09_admin_complaint_management.png` | Multi-filter table, process dialog, mandatory resolution enforcement |
| **10. Reports & Analytics** | `screenshots/10_admin_reports_analytics.png` | Timeframe filters, CSV export, formal printable HTML summary |

---

## 🎓 12. College NSP Viva & Evaluation Guide

### Frequently Asked Project Evaluation Questions:

**Q1: Why was PBKDF2 used instead of plain SHA-256 or MD5?**  
*Answer:* MD5 and basic SHA-256 are fast hash functions vulnerable to modern GPU brute-force attacks and Rainbow Tables. PBKDF2 uses a configurable work factor (65,536 iterations) and unique 16-byte cryptographically secure random salts per account, making dictionary and rainbow table attacks computationally infeasible.

**Q2: How does the system protect against SQL Injection?**  
*Answer:* Every SQL interaction in the entire application utilizes `java.sql.PreparedStatement` with typed placeholders (`?`). User inputs are treated strictly as literals, eliminating any possibility of SQL injection.

**Q3: How is multi-tenant isolation enforced between students?**  
*Answer:* All student-facing queries bind the session's authenticated `student_id` in their `WHERE` clause (e.g., `WHERE c.complaint_id = ? AND c.student_id = ?`). Even if a student manually enters another student's Complaint ID in the tracker, the query returns empty.

**Q4: How does the application handle photographic evidence?**  
*Answer:* Evidence images are validated for size (max 5MB) and mime-type (PNG, JPG, JPEG, GIF), given a unique collision-free filename, and stored in the `uploads/` directory on the server file system. The relative filename is recorded in the `complaints.evidence_image` column.

**Q5: What happens when an administrator tries to delete a student who has lodged complaints?**  
*Answer:* The foreign key `fk_complaint_student` uses `ON DELETE RESTRICT`. Furthermore, the application pre-checks the student's grievance count and warns the admin that historical records cannot be deleted, recommending account deactivation instead.

---

## 📄 License & Attribution

Developed as a Non-Syllabus Project (NSP) for B.Tech Computer Science / Information Technology Engineering.  
Designed and engineered using Clean Architecture, OOP Principles, and Robust Database Design.

