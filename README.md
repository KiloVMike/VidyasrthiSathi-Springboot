<div align="center">
  <h1>VidyarthiSathi</h1>
  <p>
    <strong>Student Academic Dashboard &amp; Management System</strong>
  </p>
  <p>
    <img src="https://img.shields.io/badge/Java-21-%23ED8B00?logo=openjdk&logoColor=white" alt="Java 21">
    <img src="https://img.shields.io/badge/Spring_Boot-4.1.0-%236DB33F?logo=springboot&logoColor=white" alt="Spring Boot 4.1.0">
    <img src="https://img.shields.io/badge/MySQL-8.0-%234479A1?logo=mysql&logoColor=white" alt="MySQL 8.0">
    <img src="https://img.shields.io/badge/Thymeleaf-3.1-%23005C0F?logo=thymeleaf&logoColor=white" alt="Thymeleaf 3.1">
    <img src="https://img.shields.io/badge/Bootstrap-5.3-%237952B3?logo=bootstrap&logoColor=white" alt="Bootstrap 5.3">
    <img src="https://img.shields.io/badge/Maven-3.9-%23C71A36?logo=apachemaven&logoColor=white" alt="Maven 3.9">
    <img src="https://img.shields.io/badge/license-MIT-green" alt="License MIT">
  </p>
</div>

---

## Overview

**VidyarthiSathi** ("Student Companion") is a role-based academic management web application built with Spring Boot 4. It serves three user roles — **Admin**, **Teacher**, and **Student** — each with tailored dashboards and functionality for managing subjects, assignments, attendance, exams, notices, timetables, and study materials.

---

## Features

### Role-Based Access

| Role | Privileges |
|------|-----------|
| **Admin** | Full system control — manage users, subjects, teachers, generate reports, view all dashboards |
| **Teacher** | Manage subjects, post assignments, record attendance & marks, upload study materials, send notices |
| **Student** | View personal dashboard, submit assignments, track attendance & marks, access materials & notices |

### Modules

- **Dashboard** — Role-specific home page with key metrics and quick actions
- **Subjects** — Create, assign teachers, enroll students
- **Assignments** — Post (Teacher), submit files (Student), track submissions
- **Attendance** — Mark & view attendance records per subject
- **Exams & Marks** — Schedule exams, record & view marks
- **Notices** — Publish and view notices by role
- **Study Materials** — Upload & browse subject-wise resources
- **Timetable** — Schedule & view class timetables
- **Reports** — Admin statistics, attendance & marks reports, Excel/PDF export
- **Google Classroom Sync** — OAuth2 integration to pull courses & coursework

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| **Backend** | Java 21, Spring Boot 4.1.0, Spring Security, Spring Data JPA, Spring OAuth2 Client |
| **Frontend** | Thymeleaf 3.1, Bootstrap 5.3, HTML5, CSS3 |
| **Database** | MySQL 8.0 |
| **Build** | Maven 3.9 |
| **Export** | OpenPDF (PDF), Apache POI (Excel) |
| **File Upload** | Multipart file upload for assignment submissions |

---

## Project Structure

```
src/
├── main/
│   ├── java/com/krishna/vidyarthisathi/
│   │   ├── config/          # Security, DataInitializer
│   │   ├── controller/      # ~18 controllers (Auth, Student, Teacher, Admin, etc.)
│   │   ├── dto/             # Data Transfer Objects
│   │   ├── entity/          # JPA entities (User, Subject, Assignment, etc.)
│   │   ├── repository/      # Spring Data JPA repositories
│   │   └── service/         # Business logic layer (interfaces + impl)
│   └── resources/
│       ├── static/css/      # Custom styles
│       └── templates/       # Thymeleaf views (fragments, dashboards, modules)
└── test/                    # Application tests
```

---

## Getting Started

### Prerequisites

- Java 21+
- MySQL 8.0+
- Maven 3.9+

### Setup

```bash
# 1. Clone the repository
git clone https://github.com/KiloVMike/VidyasrthiSathi-Springboot.git
cd VidyasrthiSathi-Springboot

# 2. Create the MySQL database
mysql -u root -p -e "CREATE DATABASE vidyarthi_sathi;"

# 3. (Optional) Configure environment variables in .env
echo "GOOGLE_CLIENT_ID=your-client-id" >> .env
echo "GOOGLE_CLIENT_SECRET=your-client-secret" >> .env

# 4. Run the application
./mvnw spring-boot:run
```

The app starts at `http://localhost:8080`. Default credentials are seeded by `DataInitializer` (check the class for predefined users).

---

## Default Login Credentials

Credentials are seeded on first run by `DataInitializer`. Refer to the class or configure via `application.properties`.

---

## Screenshots

<!-- Add screenshots here -->
| Dashboard | Attendance |
|-----------|-----------|
| _Coming Soon_ | _Coming Soon_ |

---

## License

Distributed under the MIT License.
