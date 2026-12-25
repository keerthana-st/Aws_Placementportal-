# AWS-Based Student Placement Portal

A full-stack campus placement management portal built with **Java 21, Spring Boot 4, Spring Security (JWT + RBAC), MySQL 8.0**, and a responsive **HTML5 + CSS3 + Bootstrap 5 + Vanilla JavaScript (Fetch API)** frontend.

---

## Features Implemented

### Authentication & Security
- Stateless **JWT Authentication** (`jjwt 0.13.0`, HMAC-SHA256) with **BCrypt** password hashing.
- Role-based access control: `ROLE_STUDENT` and `ROLE_ADMIN`.
- Deactivated student accounts are blocked at login **and** rejected on existing JWTs.
- Permits `DispatcherType.ERROR` & `/error` so `400/404/405/500` errors are never masked as `401`.
- Clear JSON responses for `401`, `403`, `404`, `409`, `400`, `413`, and `500`.
- CORS configured via environment variable (`CORS_ORIGINS`).
- Secrets externalized via environment variables (no hardcoded credentials in properties).

### Student Portal (`student-dashboard.html`)
- Registration with duplicate email & college+register-number validation (`409 Conflict`).
- Profile management (personal, academic, 10th/12th, CGPA, backlogs, LinkedIn, GitHub, skills, certifications) with profile completion percentage.
- Resume upload/download (`PDF`, `DOC`, `DOCX`, max 5 MB) with metadata tracking and S3-ready storage layer.
- Browse active jobs with **automated eligibility evaluation** (CGPA, 10th/12th %, backlogs, department, graduation year, deadline) and exact ineligibility reasons.
- Apply for eligible jobs with duplicate-application protection and optional cover note; withdraw `APPLIED` applications.
- Application status tracking & notification center (mark read / mark all read).

### Admin Portal (`admin-dashboard.html`)
- Live placement analytics dashboard (students, active/inactive split, companies, open jobs, applications, placed count, placement rate %, status bars, department distribution, recent applications).
- Student management: search, filter by department/status, view full details, download resume, activate/deactivate, safe delete (protects `SELECTED` students unless `force=true`).
- Company management: full CRUD + active/inactive toggle.
- Placement drive management: full CRUD + status (`UPCOMING`, `ONGOING`, `COMPLETED`, `CANCELLED`).
- Job management: full CRUD with eligibility criteria, package LPA, deadline, open/closed toggle. Auto-notifies students when an active job is posted.
- Application management: filter by company, job, status, search; download resumes; update status (`SHORTLISTED`, `INTERVIEW_SCHEDULED`, `SELECTED`, `REJECTED`) with remarks & automatic student notifications.
- Broadcast announcements to all students or an individual student.

---

## Tech Stack
- **Backend:** Java 21, Spring Boot 4.2.0, Spring Web MVC, Spring Data JPA, Hibernate, Spring Security, JWT (`jjwt 0.13.0`), Jakarta Validation, Maven.
- **Database:** MySQL 8.0 (`aws_placementportal`).
- **Frontend:** HTML5, CSS3, Bootstrap 5.3, Bootstrap Icons, Vanilla JavaScript, Fetch API (served from `src/main/resources/static/`).
- **Cloud Target:** AWS (EC2, RDS MySQL, S3, ALB, CloudFront, Route 53, IAM, VPC, CloudWatch). See [aws/deploy-guide.md](aws/deploy-guide.md).

---

## Local Setup & Running

### 1. Database
Start MySQL 8.0 and create the database (or run `database/schema.sql`):
```sql
CREATE DATABASE aws_placementportal;
```

### 2. Required Environment Variables
Set these in your IntelliJ Run Configuration (or terminal):
```bash
DB_PASSWORD=<your_mysql_root_password>
JWT_SECRET=<your_base64_256bit_secret>
```
Optional overrides:
```bash
DB_URL=jdbc:mysql://localhost:3306/aws_placementportal
DB_USERNAME=root
PORT=8080
ADMIN_EMAIL=admin@placementportal.com
ADMIN_PASSWORD=<strong_password>
UPLOAD_DIR=uploads/resumes
CORS_ORIGINS=http://localhost:8080,http://127.0.0.1:8080
```

> **Security:** Never commit `secret key.txt`, `.env`, or passwords to GitHub. `secret key.txt` and `uploads/` are already ignored in `.gitignore`.

### 3. Build & Run
```bash
./mvnw spring-boot:run
```
(Or run `PlacementportalApplication.java` directly from IntelliJ IDEA.)

### 4. Open in Browser
- Landing Page: `http://localhost:8080/`
- Login (Student / Admin): `http://localhost:8080/login.html`
- Student Registration: `http://localhost:8080/register.html`
- Health Check: `http://localhost:8080/api/health`

Default seeded admin account (unless overridden via env vars):
- Email: `admin@placementportal.com`
- Password: `Admin@123` *(change before deploying!)*

---

## REST API Overview

| Role | Method & Endpoint | Description |
| --- | --- | --- |
| Public | `GET /api/health` | Service health check |
| Public | `GET /api/public/stats` | Landing page live counts |
| Public | `POST /api/students/register` | Register a new student (`201`) |
| Public | `POST /api/students/login` | Student login → JWT (`200`) |
| Public | `POST /api/admin/login` | Admin login → JWT (`200`) |
| Auth | `GET /api/auth/me` | Verify JWT and inspect current identity & role |
| Student | `POST /api/students/change-password` | Change logged-in student password |
| Student | `GET / PUT /api/students/profile` | View / update profile |
| Student | `POST / GET /api/students/resume` | Upload / view resume metadata |
| Student | `GET /api/students/resume/download` | Download own resume |
| Student | `GET /api/students/dashboard` | Student KPI dashboard |
| Student | `GET /api/students/jobs`, `/{jobId}` | Jobs with computed eligibility |
| Student | `POST / GET /api/students/applications` | Apply / view applications |
| Student | `DELETE /api/students/applications/{id}` | Withdraw `APPLIED` application |
| Student | `GET /api/students/notifications` | View notifications |
| Student | `PATCH /api/students/notifications/{id}/read`, `/read-all` | Mark read |
| Auth | `GET /api/companies`, `/api/drives`, `/api/jobs` | Shared read catalog |
| Admin | `GET /api/admin/dashboard` | Admin analytics |
| Admin | `POST /api/admin/change-password` | Change logged-in admin password |
| Admin | `GET / PUT / PATCH / DELETE /api/admin/students/**` | Student management + resume download |
| Admin | `GET /api/admin/students/export` | Export filtered students as CSV |
| Admin | `POST / GET / PUT / PATCH / DELETE /api/admin/companies/**` | Company management |
| Admin | `POST / GET / PUT / DELETE /api/admin/drives/**` | Placement drive management |
| Admin | `POST / GET / PUT / PATCH / DELETE /api/admin/jobs/**` | Job management |
| Admin | `GET / PATCH /api/admin/applications/**` | Filter & update applications |
| Admin | `GET /api/admin/applications/export` | Export filtered applications as CSV |
| Admin | `POST / GET /api/admin/notifications` | Send & list announcements |

---

## Postman Authorization Test Matrix

| Test | Expected |
| --- | --- |
| `GET /api/students/profile` without JWT | `401 Unauthorized` (JSON) |
| `GET /api/students/profile` with invalid/expired JWT | `401 Unauthorized` (JSON) |
| `GET /api/students/profile` with valid Student JWT | `200 OK` |
| `GET /api/admin/dashboard` with valid Admin JWT | `200 OK` |
| `GET /api/admin/dashboard` with valid Student JWT | `403 Forbidden` (JSON) |
| `POST /api/admin/login` with wrong password | `401 Unauthorized` (`Invalid email or password`) |

---

## Database Tables (`database/schema.sql`)
`admins`, `students`, `companies`, `placement_drives`, `jobs`, `applications`, `resumes`, `notifications`.

---

## Pre-GitHub Security Checklist
- [ ] Delete `secret key.txt` from the project folder after copying `JWT_SECRET` into your environment variables.
- [ ] Confirm `git status` does **not** list `secret key.txt`, `.env`, or `uploads/`.
- [ ] Change default `ADMIN_PASSWORD` before deploying to AWS.
