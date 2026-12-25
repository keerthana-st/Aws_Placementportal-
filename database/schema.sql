-- =============================================================================
-- AWS-Based Student Placement Portal - MySQL 8.0 Reference Schema
-- Database: aws_placementportal
-- Note: Hibernate ddl-auto=update creates/updates these tables automatically.
--       Run this script only if you want to create the schema manually first.
-- =============================================================================

CREATE DATABASE IF NOT EXISTS aws_placementportal
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE aws_placementportal;

-- 1. Admins
CREATE TABLE IF NOT EXISTS admins (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name   VARCHAR(255) NOT NULL,
    email       VARCHAR(255) NOT NULL,
    password    VARCHAR(255) NOT NULL,
    role        VARCHAR(255) NOT NULL DEFAULT 'ROLE_ADMIN',
    created_at  DATETIME(6),
    CONSTRAINT uk_admins_email UNIQUE (email)
);

-- 2. Students
CREATE TABLE IF NOT EXISTS students (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name           VARCHAR(100) NOT NULL,
    register_number     VARCHAR(30)  NOT NULL,
    email               VARCHAR(150) NOT NULL,
    mobile_number       VARCHAR(15)  NOT NULL,
    date_of_birth       DATE,
    gender              VARCHAR(30),
    city                VARCHAR(100),
    password            VARCHAR(255) NOT NULL,
    college_name        VARCHAR(255) NOT NULL,
    degree              VARCHAR(50),
    department          VARCHAR(50),
    admission_year      INT,
    graduation_year     INT,
    tenth_percentage    DECIMAL(5,2),
    tenth_board         VARCHAR(100),
    twelfth_percentage  DECIMAL(5,2),
    twelfth_board       VARCHAR(100),
    cgpa                DECIMAL(4,2),
    current_semester    INT,
    active_backlogs     INT,
    arrear_history      INT,
    education_gap_years INT,
    linked_in_url       VARCHAR(255),
    github_url          VARCHAR(255),
    skills              VARCHAR(500),
    certifications      VARCHAR(500),
    resume_file_name    VARCHAR(255),
    resume_path         VARCHAR(500),
    resume_uploaded_at  DATETIME(6),
    active              BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          DATETIME(6) NOT NULL,
    updated_at          DATETIME(6),
    CONSTRAINT uk_students_email UNIQUE (email),
    CONSTRAINT uk_college_register UNIQUE (college_name, register_number)
);

-- 3. Companies
CREATE TABLE IF NOT EXISTS companies (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(150) NOT NULL,
    industry      VARCHAR(100),
    location      VARCHAR(150),
    website       VARCHAR(255),
    description   TEXT,
    contact_name  VARCHAR(100),
    contact_email VARCHAR(150),
    contact_phone VARCHAR(20),
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_at    DATETIME(6) NOT NULL,
    updated_at    DATETIME(6),
    CONSTRAINT uk_companies_name UNIQUE (name)
);

-- 4. Placement Drives
CREATE TABLE IF NOT EXISTS placement_drives (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    title         VARCHAR(150) NOT NULL,
    description   TEXT,
    academic_year VARCHAR(20),
    drive_date    DATE,
    venue         VARCHAR(150),
    status        VARCHAR(30) NOT NULL DEFAULT 'UPCOMING',
    created_at    DATETIME(6) NOT NULL,
    updated_at    DATETIME(6)
);

-- 5. Jobs
CREATE TABLE IF NOT EXISTS jobs (
    id                      BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id              BIGINT NOT NULL,
    drive_id                BIGINT,
    title                   VARCHAR(150) NOT NULL,
    description             TEXT,
    location                VARCHAR(150),
    job_type                VARCHAR(30) NOT NULL DEFAULT 'FULL_TIME',
    package_lpa             DECIMAL(8,2),
    min_cgpa                DECIMAL(4,2),
    min_tenth_percentage    DECIMAL(5,2),
    min_twelfth_percentage  DECIMAL(5,2),
    max_active_backlogs     INT,
    eligible_departments    VARCHAR(255),
    graduation_year         INT,
    required_skills         VARCHAR(500),
    deadline                DATE,
    openings                INT,
    active                  BOOLEAN NOT NULL DEFAULT TRUE,
    created_at              DATETIME(6) NOT NULL,
    updated_at              DATETIME(6),
    CONSTRAINT fk_jobs_company FOREIGN KEY (company_id) REFERENCES companies (id),
    CONSTRAINT fk_jobs_drive   FOREIGN KEY (drive_id)   REFERENCES placement_drives (id),
    INDEX idx_jobs_company (company_id),
    INDEX idx_jobs_active_deadline (active, deadline)
);

-- 6. Applications
CREATE TABLE IF NOT EXISTS applications (
    id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id           BIGINT NOT NULL,
    job_id               BIGINT NOT NULL,
    status               VARCHAR(30) NOT NULL DEFAULT 'APPLIED',
    resume_snapshot_name VARCHAR(255),
    resume_snapshot_path VARCHAR(500),
    cover_note           VARCHAR(1000),
    admin_remarks        VARCHAR(500),
    applied_at           DATETIME(6) NOT NULL,
    updated_at           DATETIME(6),
    CONSTRAINT uk_student_job UNIQUE (student_id, job_id),
    CONSTRAINT fk_applications_student FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_applications_job     FOREIGN KEY (job_id)     REFERENCES jobs (id),
    INDEX idx_applications_student (student_id),
    INDEX idx_applications_job (job_id),
    INDEX idx_applications_status (status)
);

-- 7. Resumes
CREATE TABLE IF NOT EXISTS resumes (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id         BIGINT NOT NULL,
    original_file_name VARCHAR(255) NOT NULL,
    stored_file_name   VARCHAR(255) NOT NULL,
    storage_type       VARCHAR(20)  NOT NULL DEFAULT 'LOCAL',
    storage_path       VARCHAR(500) NOT NULL,
    content_type       VARCHAR(100),
    file_size_bytes    BIGINT,
    active             BOOLEAN NOT NULL DEFAULT TRUE,
    uploaded_at        DATETIME(6) NOT NULL,
    CONSTRAINT fk_resumes_student FOREIGN KEY (student_id) REFERENCES students (id),
    INDEX idx_resumes_student (student_id)
);

-- 8. Notifications
CREATE TABLE IF NOT EXISTS notifications (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    recipient_type VARCHAR(30)   NOT NULL,
    recipient_id   BIGINT,
    title          VARCHAR(150)  NOT NULL,
    message        VARCHAR(1000) NOT NULL,
    type           VARCHAR(30)   NOT NULL DEFAULT 'INFO',
    is_read        BOOLEAN       NOT NULL DEFAULT FALSE,
    created_at     DATETIME(6)   NOT NULL,
    INDEX idx_notifications_recipient (recipient_type, recipient_id),
    INDEX idx_notifications_created (created_at)
);
