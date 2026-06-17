package com.krishna.vidyarthisathi.controller;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.ByteArrayOutputStream;

@Controller
@RequestMapping("/report")
public class ProjectReportController {

    @GetMapping("/project")
    public ResponseEntity<byte[]> generateProjectReport() {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, baos);
            document.open();

            Font titleFont = new Font(Font.HELVETICA, 22, Font.BOLD, new Color(0, 51, 102));
            Font headingFont = new Font(Font.HELVETICA, 16, Font.BOLD, new Color(0, 51, 102));
            Font subheadingFont = new Font(Font.HELVETICA, 13, Font.BOLD, new Color(51, 51, 51));
            Font bodyFont = new Font(Font.HELVETICA, 11, Font.NORMAL);
            Font boldBody = new Font(Font.HELVETICA, 11, Font.BOLD);
            Font codeFont = new Font(Font.COURIER, 10, Font.NORMAL);

            addTitlePage(document, titleFont, headingFont, bodyFont, boldBody, codeFont, subheadingFont);

            document.close();
            byte[] bytes = baos.toByteArray();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("filename", "VidyarthiSathi_Project_Report.pdf");
            headers.setContentLength(bytes.length);

            return ResponseEntity.ok().headers(headers).body(bytes);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate project report", e);
        }
    }

    @GetMapping("/viva-prep")
    public ResponseEntity<byte[]> generateVivaPrep() {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, baos);
            document.open();

            Font titleFont = new Font(Font.HELVETICA, 22, Font.BOLD, new Color(0, 51, 102));
            Font headingFont = new Font(Font.HELVETICA, 15, Font.BOLD, new Color(0, 51, 102));
            Font subheadingFont = new Font(Font.HELVETICA, 12, Font.BOLD, new Color(51, 51, 51));
            Font bodyFont = new Font(Font.HELVETICA, 10, Font.NORMAL);
            Font boldBody = new Font(Font.HELVETICA, 10, Font.BOLD);
            Font codeFont = new Font(Font.COURIER, 9, Font.NORMAL);

            addVivaContent(document, titleFont, headingFont, bodyFont, boldBody, codeFont, subheadingFont);

            document.close();
            byte[] bytes = baos.toByteArray();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("filename", "VidyarthiSathi_Viva_Preparation.pdf");
            headers.setContentLength(bytes.length);

            return ResponseEntity.ok().headers(headers).body(bytes);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate viva preparation document", e);
        }
    }

    private void addTitlePage(Document document, Font titleFont, Font headingFont, Font bodyFont,
                               Font boldBody, Font codeFont, Font subheadingFont) throws DocumentException {
        Paragraph title = new Paragraph("VidyarthiSathi", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        Paragraph subtitle = new Paragraph("Student Academic Dashboard & Management System\n\n", bodyFont);
        subtitle.setAlignment(Element.ALIGN_CENTER);
        document.add(subtitle);

        document.add(new Paragraph("1. Project Overview", headingFont));
        document.add(new Paragraph("VidyarthiSathi is a web-based Student Academic Dashboard and Management System "
                + "built with Java Spring Boot. It provides a centralized platform for students, teachers, and "
                + "administrators to manage academic activities such as assignments, attendance, exams, timetables, "
                + "notices, and study materials.\n", bodyFont));

        document.add(new Paragraph("2. Tech Stack", headingFont));
        addTable(document, new String[][]{
                {"Category", "Technology"},
                {"Backend", "Java 21, Spring Boot 4.1.0, Spring Security, Spring Data JPA"},
                {"Frontend", "Thymeleaf, Bootstrap 5, HTML5, CSS3"},
                {"Database", "MySQL 8.0"},
                {"Build Tool", "Maven"},
                {"PDF Generation", "OpenPDF 2.0.3"},
                {"Excel Export", "Apache POI 5.4.0"},
                {"OAuth 2.0", "Spring Security OAuth2 Client (Google Classroom)"},
                {"ORM", "Hibernate 7.4"},
                {"Validation", "Jakarta Bean Validation"},
                {"Lombok", "Project Lombok (code generation)"},
        }, bodyFont, boldBody);

        document.add(new Paragraph("\n3. Roles & Access Control", headingFont));
        addTable(document, new String[][]{
                {"Role", "Permissions"},
                {"ADMIN", "Full access — manage subjects, timetable, notices, reports; oversee all modules"},
                {"TEACHER", "Manage assignments, attendance, exams/marks, notices, study materials, subjects"},
                {"STUDENT", "View assignments, attendance, marks, timetable, notices, study materials, subjects"},
        }, bodyFont, boldBody);

        document.add(new Paragraph("\n4. Features by Module", headingFont));

        document.add(new Paragraph("4.1 Authentication & Authorization", subheadingFont));
        document.add(new Paragraph("- Custom login page with Spring Security\n"
                + "- BCrypt password encryption\n"
                + "- Role-based redirect after login (separate dashboards for Admin, Teacher, Student)\n"
                + "- Session-based authentication\n"
                + "- CSRF protection enabled\n", bodyFont));

        document.add(new Paragraph("4.2 User Management", subheadingFont));
        document.add(new Paragraph("- User registration with auto role assignment\n"
                + "- Auto-creation of StudentProfile or TeacherProfile on registration\n"
                + "- Seeded default admin account\n", bodyFont));

        document.add(new Paragraph("4.3 Subjects Management", subheadingFont));
        document.add(new Paragraph("- Full CRUD by Admin and Teacher\n"
                + "- Search by name/code\n"
                + "- Filter by semester\n"
                + "- Paginated listing\n"
                + "- Faculty assignment\n", bodyFont));

        document.add(new Paragraph("4.4 Assignments", subheadingFont));
        document.add(new Paragraph("- Teacher creates assignments with due dates\n"
                + "- Students can view and update status (PENDING/SUBMITTED/GRADED)\n"
                + "- Inline status update via dropdown\n"
                + "- Google Classroom sync integration\n", bodyFont));

        document.add(new Paragraph("4.5 Attendance", subheadingFont));
        document.add(new Paragraph("- Teachers mark attendance per subject\n"
                + "- Students view their attendance records\n"
                + "- Percentage calculation\n", bodyFont));

        document.add(new Paragraph("4.6 Exams & Marks", subheadingFont));
        document.add(new Paragraph("- Teachers create exams and enter marks\n"
                + "- Students view their marks\n"
                + "- Average percentage calculation\n", bodyFont));

        document.add(new Paragraph("4.7 Timetable", subheadingFont));
        document.add(new Paragraph("- Admin manages timetable entries\n"
                + "- Students view timetable grouped by day of week\n", bodyFont));

        document.add(new Paragraph("4.8 Notices", subheadingFont));
        document.add(new Paragraph("- Teachers and Admins post notices\n"
                + "- Students view recent notices\n", bodyFont));

        document.add(new Paragraph("4.9 Study Materials", subheadingFont));
        document.add(new Paragraph("- Teachers upload study materials\n"
                + "- Students browse and view materials\n", bodyFont));

        document.add(new Paragraph("4.10 Reports & Export", subheadingFont));
        document.add(new Paragraph("- Admin dashboard with statistics\n"
                + "- Attendance report (PDF + Excel)\n"
                + "- Marks report (PDF + Excel)\n"
                + "- Assignments report (Excel)\n", bodyFont));

        document.add(new Paragraph("4.11 Google Classroom Integration (Phase 5)", subheadingFont));
        document.add(new Paragraph("- OAuth 2.0 authorization with Google\n"
                + "- Fetch courses and coursework from Google Classroom API\n"
                + "- Sync assignments to local database (deduplicated by externalId)\n"
                + "- Sync history tracking with ClassroomSyncLog\n"
                + "- Manual \"Sync Now\" button\n", bodyFont));

        document.add(new Paragraph("5. Database Schema", headingFont));
        addTable(document, new String[][]{
                {"Entity", "Table", "Key Fields"},
                {"User", "users", "id, email, password, full_name, role_id, enabled"},
                {"Role", "roles", "id, name"},
                {"StudentProfile", "student_profiles", "id, user_id, enrollment_no, course, semester"},
                {"TeacherProfile", "teacher_profiles", "id, user_id, employee_code, department"},
                {"Subject", "subjects", "id, subject_code, subject_name, semester, credits, faculty_id"},
                {"Assignment", "assignments", "id, title, subject_id, due_date, status, source, external_id"},
                {"Attendance", "attendance", "id, student_id, subject_id, date, status, marked_by"},
                {"Exam", "exams", "id, title, subject_id, exam_date, max_marks"},
                {"Mark", "marks", "id, exam_id, student_id, marks_obtained"},
                {"Notice", "notices", "id, title, content, posted_by, posted_date"},
                {"TimetableEntry", "timetable_entries", "id, subject_id, day_of_week, start_time, end_time, room"},
                {"StudyMaterial", "study_materials", "id, subject_id, title, file_path, uploaded_by"},
                {"ClassroomSyncLog", "classroom_sync_logs", "id, user_id, synced_at, status, courses_found, assignments_synced"},
        }, bodyFont, boldBody);

        document.add(new Paragraph("\n6. API Endpoints", headingFont));
        addTable(document, new String[][]{
                {"Endpoint", "Method", "Access", "Description"},
                {"/login", "GET/POST", "Public", "Custom login page"},
                {"/register", "GET/POST", "Public", "User registration"},
                {"/admin/dashboard", "GET", "ADMIN", "Admin dashboard"},
                {"/admin/subjects", "GET/POST", "ADMIN", "Subject CRUD"},
                {"/admin/timetable", "GET/POST", "ADMIN", "Timetable management"},
                {"/admin/notices", "GET/POST", "ADMIN", "Notice management"},
                {"/teacher/dashboard", "GET", "TEACHER", "Teacher dashboard"},
                {"/teacher/subjects", "GET/POST", "TEACHER", "Subject CRUD"},
                {"/teacher/assignments", "GET/POST", "TEACHER", "Assignment management"},
                {"/teacher/attendance", "GET/POST", "TEACHER", "Attendance marking"},
                {"/teacher/exams", "GET/POST", "TEACHER", "Exam & marks management"},
                {"/student/dashboard", "GET", "STUDENT", "Student dashboard"},
                {"/student/subjects", "GET", "STUDENT", "View subjects"},
                {"/student/assignments", "GET", "STUDENT", "View assignments"},
                {"/student/attendance", "GET", "STUDENT", "View attendance"},
                {"/student/exams", "GET", "STUDENT", "View marks"},
                {"/student/timetable", "GET", "STUDENT", "View timetable"},
                {"/classroom", "GET", "Auth", "Google Classroom status"},
                {"/classroom/sync", "POST", "Auth", "Trigger Google sync"},
                {"/export/attendance/pdf", "GET", "Auth", "Attendance PDF report"},
                {"/export/attendance/excel", "GET", "Auth", "Attendance Excel report"},
                {"/export/marks/pdf", "GET", "Auth", "Marks PDF report"},
                {"/export/marks/excel", "GET", "Auth", "Marks Excel report"},
                {"/export/assignments/excel", "GET", "Auth", "Assignments Excel report"},
                {"/report/project", "GET", "Public", "This project report PDF"},
        }, bodyFont, boldBody);

        document.add(new Paragraph("\n7. Project Structure", headingFont));
        document.add(new Paragraph("src/main/java/com/krishna/vidyarthisathi/\n"
                + "  ├── config/          — SecurityConfig, DataInitializer\n"
                + "  ├── controller/      — 15 controllers (Auth, Home, Subject, Assignment, etc.)\n"
                + "  ├── dto/             — Data Transfer Objects (SubjectDto)\n"
                + "  ├── entity/          — 13 JPA entities\n"
                + "  ├── repository/      — 13 Spring Data JPA repositories\n"
                + "  ├── service/         — Service interfaces\n"
                + "  └── service/impl/    — Service implementations\n\n"
                + "src/main/resources/templates/\n"
                + "  ├── fragments/       — head, navbar, sidebar, footer\n"
                + "  ├── subjects/        — Subject list/form templates\n"
                + "  ├── assignments/     — Assignment templates\n"
                + "  ├── attendance/      — Attendance templates\n"
                + "  ├── exams/           — Exam templates\n"
                + "  ├── notices/         — Notice templates\n"
                + "  ├── timetable/       — Timetable templates\n"
                + "  ├── materials/       — Study material templates\n"
                + "  ├── reports/         — Report templates\n"
                + "  ├── classroom/       — Google Classroom templates\n"
                + "  ├── dashboard/       — Role-based dashboards\n"
                + "  └── ...              — index, login, register, error\n", bodyFont));

        document.add(new Paragraph("8. Setup Instructions", headingFont));
        document.add(new Paragraph("Prerequisites:\n"
                + "  - Java 21\n"
                + "  - MySQL 8.0+\n"
                + "  - Maven\n\n"
                + "Steps:\n"
                + "  1. Create database: vidyarthi_sathi\n"
                + "  2. Configure application.properties (datasource, Google OAuth credentials)\n"
                + "  3. Create .env file with GOOGLE_CLIENT_ID and GOOGLE_CLIENT_SECRET\n"
                + "  4. Run: mvnw spring-boot:run\n"
                + "  5. Access: http://localhost:8080\n"
                + "  6. Default admin: admin@vidyarthisathi.com / admin123\n", bodyFont));

        document.add(new Paragraph("9. Google Classroom Setup", headingFont));
        document.add(new Paragraph("1. Go to https://console.cloud.google.com/\n"
                + "2. Create project → Enable Google Classroom API\n"
                + "3. Create OAuth 2.0 Web Application credentials\n"
                + "4. Add redirect URI: http://localhost:8080/login/oauth2/code/google\n"
                + "5. Copy Client ID & Secret to .env file\n"
                + "6. Login as Teacher/Student → Click Google Classroom in sidebar → Connect → Sync\n", bodyFont));

        document.add(new Paragraph("\n\n--- End of Report ---\n", new Font(Font.HELVETICA, 10, Font.ITALIC)));
    }

    private void addVivaContent(Document document, Font titleFont, Font headingFont, Font bodyFont,
                                 Font boldBody, Font codeFont, Font subheadingFont) throws DocumentException {
        Paragraph title = new Paragraph("VidyarthiSathi - Viva Preparation Guide", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        Paragraph subtitle = new Paragraph("Technical Questions & Answers for Viva Voce\n\n", bodyFont);
        subtitle.setAlignment(Element.ALIGN_CENTER);
        document.add(subtitle);

        document.add(new Paragraph("Q1. What are the features of this project?", headingFont));
        document.add(new Paragraph("VidyarthiSathi is a Student Academic Dashboard & Management System with 12 modules:\n"
                + "1. Authentication & Authorization — Login/Register with role-based access (Admin, Teacher, Student)\n"
                + "2. User Management — Registration with auto profile creation\n"
                + "3. Subjects Management — Full CRUD with search, filter by semester, pagination\n"
                + "4. Assignments — Teachers create, students view/submit files, status tracking\n"
                + "5. Attendance Tracking — Teachers mark per subject, students view with percentage\n"
                + "6. Exams & Marks — Teachers create exams and enter marks, students view results\n"
                + "7. Timetable — Admin manages weekly schedule, students view grouped by day\n"
                + "8. Notices — Teachers/Admin post, students read with category filtering\n"
                + "9. Study Materials — Teachers upload resources, students browse\n"
                + "10. Reports & Export — PDF (OpenPDF) and Excel (Apache POI) downloads\n"
                + "11. Google Classroom Integration — OAuth2 sync with Google Classroom API\n"
                + "12. Role-based Dashboards — Separate views for Admin, Teacher, Student\n", bodyFont));

        document.add(new Paragraph("Q2. How did we implement each feature technically?", headingFont));
        document.add(new Paragraph("Architecture: We follow the MVC (Model-View-Controller) pattern:\n"
                + "• Model: JPA Entity classes (@Entity) mapped to MySQL tables\n"
                + "• View: Thymeleaf HTML templates with Bootstrap 5 for UI\n"
                + "• Controller: @Controller classes handle HTTP requests\n"
                + "• Service: Business logic layer (@Service)\n"
                + "• Repository: Spring Data JPA interfaces for database operations\n\n"
                + "Authentication: Spring Security's form login with BCrypt password encoding. "
                + "The User entity implements UserDetails interface. A custom AuthenticationSuccessHandler "
                + "redirects users to their role-specific dashboard after login.\n\n"
                + "Role-based Access: SecurityConfig uses .requestMatchers() to restrict URLs by role. "
                + "Example: /admin/** requires ROLE_ADMIN, /teacher/** requires ROLE_TEACHER.\n\n"
                + "CRUD Operations: Each module follows the same pattern — Controller receives request, "
                + "calls Service method, Service uses Repository (Spring Data JPA) to query DB.\n\n"
                + "File Upload: Spring's MultipartFile for assignment submissions. Files stored in "
                + "uploads/assignments directory. Path saved in DB.\n\n"
                + "Pagination: Spring Data Pageable combined with custom @Query in repositories. "
                + "Thymeleaf renders pagination controls.\n\n"
                + "Search/Filter: Custom JPQL queries with LIKE operator and optional parameters. "
                + "Example: searchAssignments query filters by title, status, subjectId, teacherId.\n\n"
                + "Export: OpenPDF creates PdfPTable programmatically. Apache POI XSSFWorkbook "
                + "creates Excel sheets with styled headers and data rows.\n\n"
                + "Google Classroom: Spring Security OAuth2 Client handles the OAuth dance. "
                + "GoogleClassroomService makes REST calls to Google Classroom API v1, "
                + "fetches courses and coursework, creates local Assignment entities with "
                + "deduplication by externalId.\n", bodyFont));

        document.add(new Paragraph("Q3. How is a specific feature added technically? (Example: Attendance)", headingFont));
        document.add(new Paragraph("Attendance feature workflow:\n"
                + "1. Teacher clicks \"Attendance\" in sidebar → GET /teacher/attendance\n"
                + "2. AttendanceController.showAttendancePage() loads:\n"
                + "   - Teacher's subjects from SubjectService.findByFacultyId(teacher.getId())\n"
                + "   - All students from UserRepository\n"
                + "   - Existing Attendance records for selected subject\n"
                + "3. attendance/list.html renders:\n"
                + "   - Subject dropdown (filter by teacher's subjects)\n"
                + "   - Table of students with their attendance data\n"
                + "   - \"Update\" button opens modal to enter total/attended classes\n"
                + "4. Teacher fills modal form → POST /teacher/attendance/save\n"
                + "5. AttendanceService.saveOrUpdate() does an UPSERT:\n"
                + "   - Checks if Attendance record exists for this student+subject\n"
                + "   - If exists → updates totalClasses and attendedClasses\n"
                + "   - If not → creates new Attendance entity\n"
                + "6. Student views: GET /student/attendance → AttendanceController calls\n"
                + "   getStudentAttendance() which finds all records for that student\n"
                + "   and getStudentAttendancePercentage() computes overall %\n"
                + "7. Attendance entity has a transient method getAttendancePercentage()\n"
                + "   that calculates: (attendedClasses / totalClasses) * 100\n", bodyFont));

        document.add(new Paragraph("Q4. What new feature can be added? If yes, what will be the workflow?", headingFont));
        document.add(new Paragraph("Suggested new feature: Leave Application System\n\n"
                + "Workflow:\n"
                + "1. Create new Entity: LeaveApplication (id, student, subject, fromDate, toDate, "
                + "reason, status[PENDING/APPROVED/REJECTED], appliedDate, approvedBy)\n"
                + "2. Create repository: LeaveApplicationRepository with custom queries\n"
                + "3. Student submits leave → POST /student/leaves/apply → LeaveApplicationService.create()\n"
                + "   - Attaches document (medical certificate, etc.) via MultipartFile\n"
                + "4. Teacher views pending leaves → GET /teacher/leaves → lists all pending\n"
                + "5. Teacher approves/rejects → POST /teacher/leaves/{id}/approve or /reject\n"
                + "6. On approval → attendance auto-marked (attendedClasses incremented)\n"
                + "7. Student views status on their dashboard → GET /student/leaves\n"
                + "8. Notifications via existing Notice system auto-posted on status change\n\n"
                + "Other possible features:\n"
                + "• Fee Management — Track fee payments, generate receipts\n"
                + "• Library System — Book catalog, issue/return tracking\n"
                + "• Discussion Forum — Students/Teachers post queries and replies\n"
                + "• Real-time Notifications — WebSocket-based alerts for new assignments/exams\n"
                + "• Mobile App — REST API layer for Android/iOS frontend\n", bodyFont));

        document.add(new Paragraph("Q5. How is the database connection established?", headingFont));
        document.add(new Paragraph("Configuration files:\n"
                + "• File: src/main/resources/application.properties\n"
                + "• Properties:\n"
                + "   spring.datasource.url=jdbc:mysql://localhost:3306/vidyarthi_sathi\n"
                + "   spring.datasource.username=root\n"
                + "   spring.datasource.password=admin\n"
                + "   spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver\n\n"
                + "How it works:\n"
                + "1. Spring Boot's auto-configuration reads these properties\n"
                + "2. Creates a DataSource bean (HikariCP connection pool by default)\n"
                + "3. Configures EntityManagerFactory for JPA\n"
                + "4. Hibernate acts as the JPA provider:\n"
                + "   - ddl-auto=update → Hibernate creates/updates tables automatically\n"
                + "   - Examines @Entity classes and generates CREATE TABLE/ALTER statements\n"
                + "   - show-sql=true → logs generated SQL to console for debugging\n"
                + "5. Each @Repository interface extends JpaRepository which provides:\n"
                + "   - CRUD methods (save, findById, findAll, deleteById)\n"
                + "   - Query derivation from method names (findByEmail, countByStatus)\n"
                + "   - Custom @Query annotations for complex JPQL\n\n"
                + "MySQL connection string parameters:\n"
                + "• useSSL=false → Disables SSL (for local development)\n"
                + "• serverTimezone=UTC → Sets timezone for date/time handling\n"
                + "• MySQL 8.0+ recommended with MySQLDialect\n", bodyFont));

        document.add(new Paragraph("Q6. GET vs POST — Explain with examples from our project", headingFont));
        document.add(new Paragraph("GET: Used for retrieving/reading data. Parameters visible in URL. Idempotent.\n"
                + "Examples from our project:\n"
                + "• GET /admin/subjects — Lists all subjects (paginated)\n"
                + "• GET /admin/subjects/new — Shows the create subject form\n"
                + "• GET /student/assignments — Lists assignments for student\n"
                + "• GET /teacher/attendance?subjectId=5 — Filters attendance by subject\n"
                + "• GET /export/attendance/pdf — Downloads PDF file\n\n"
                + "POST: Used for creating/updating data. Parameters in request body. Not idempotent.\n"
                + "Examples from our project:\n"
                + "• POST /register — Creates a new user account\n"
                + "• POST /admin/subjects/save — Creates or updates a subject\n"
                + "• POST /teacher/attendance/save — Saves attendance record\n"
                + "• POST /student/assignments/submit/3 — Uploads assignment file\n"
                + "• POST /classroom/sync — Triggers Google Classroom sync\n\n"
                + "Key differences implemented:\n"
                + "• GET requests for viewing data, POST for mutations\n"
                + "• POST requests include CSRF token (hidden input in forms)\n"
                + "• File uploads use POST with enctype=multipart/form-data\n"
                + "• Delete operations use GET for simplicity (though POST is more correct)\n", bodyFont));

        document.add(new Paragraph("Q7. Which files contain database credentials?", headingFont));
        document.add(new Paragraph("Primary file: src/main/resources/application.properties\n"
                + "Lines:\n"
                + "   spring.datasource.url=jdbc:mysql://localhost:3306/vidyarthi_sathi?useSSL=false&serverTimezone=UTC\n"
                + "   spring.datasource.username=root\n"
                + "   spring.datasource.password=admin\n\n"
                + "Environment variables:\n"
                + "Google OAuth2 credentials are stored in .env file at project root:\n"
                + "   GOOGLE_CLIENT_ID=xxx.apps.googleusercontent.com\n"
                + "   GOOGLE_CLIENT_SECRET=GOCSPX-xxx\n\n"
                + "Loaded via: spring.config.import=optional:file:.env\n\n"
                + "Security note: For production, credentials should be stored in environment\n"
                + "variables or a secrets manager, not hardcoded in properties files.\n", bodyFont));

        document.add(new Paragraph("Q8. Explain the MVC Architecture in our project", headingFont));
        document.add(new Paragraph("Model-View-Controller (MVC) is the core architectural pattern:\n\n"
                + "MODEL (Entity Layer):\n"
                + "• 13 JPA entities in com.krishna.vidyarthisathi.entity/\n"
                + "• Each maps to a MySQL table via @Entity and @Table annotations\n"
                + "• Relationships: @ManyToOne, @OneToOne with FetchType.LAZY\n"
                + "• Example: Subject entity has @ManyToOne to User (faculty), mapped to subjects.faculty_id\n\n"
                + "VIEW (Presentation Layer):\n"
                + "• 38 Thymeleaf templates in src/main/resources/templates/\n"
                + "• Bootstrap 5.3.3 for responsive design\n"
                + "• Fragments (head, navbar, sidebar, footer) for reusable components\n"
                + "• Server-side rendering: Thymeleaf processes HTML with th:* attributes\n"
                + "• Role-based UI: sec:authorize attribute shows/hides elements by role\n\n"
                + "CONTROLLER (Request Handling):\n"
                + "• 16 @Controller classes\n"
                + "• Each method maps to a URL endpoint via @GetMapping/@PostMapping\n"
                + "• Receives user input as @RequestParam, @PathVariable, or @ModelAttribute\n"
                + "• Delegates business logic to Service layer\n"
                + "• Returns view name (String) for Thymeleaf rendering\n\n"
                + "Data flow:\n"
                + "  Browser → HTTP Request → Controller → Service → Repository → Database\n"
                + "  Database → Repository → Service → Controller → Model → View → HTML Response\n", bodyFont));

        document.add(new Paragraph("Q9. How does Spring Security work in this project?", headingFont));
        document.add(new Paragraph("Authentication flow:\n"
                + "1. User visits /login → Spring Security's UsernamePasswordAuthenticationFilter intercepts POST\n"
                + "2. UserDetailsService bean loads User entity by email from database\n"
                + "3. DaoAuthenticationProvider verifies password using BCryptPasswordEncoder\n"
                + "4. On success: Authentication object created with GrantedAuthority = role name\n"
                + "5. Custom AuthenticationSuccessHandler checks role:\n"
                + "   - ROLE_ADMIN → redirect to /admin/dashboard\n"
                + "   - ROLE_TEACHER → redirect to /teacher/dashboard\n"
                + "   - ROLE_STUDENT → redirect to /student/dashboard\n"
                + "6. Session created (JSESSIONID cookie)\n\n"
                + "Authorization flow:\n"
                + "1. Each request passes through SecurityFilterChain\n"
                + "2. FilterSecurityInterceptor checks the user's GrantedAuthority against URL patterns\n"
                + "3. /admin/** requires hasRole('ADMIN'), /teacher/** requires hasRole('TEACHER'), etc.\n"
                + "4. Public endpoints (/, /login, /register, /css/**) have permitAll()\n\n"
                + "CSRF Protection:\n"
                + "• Enabled by default in Spring Security\n"
                + "• All POST forms include hidden CSRF token: ${_csrf.token}\n"
                + "• Prevents Cross-Site Request Forgery attacks\n\n"
                + "OAuth2 Client:\n"
                + "• .oauth2Client(withDefaults()) enables Google OAuth2 flow\n"
                + "• Used exclusively for Google Classroom API access\n"
                + "• Separate from the form login authentication\n", bodyFont));

        document.add(new Paragraph("Q10. How does file upload work for assignment submission?", headingFont));
        document.add(new Paragraph("Configuration:\n"
                + "• application.properties: spring.servlet.multipart.max-file-size=10MB\n"
                + "• Upload directory: app.upload.dir=uploads/assignments\n\n"
                + "Student submits assignment:\n"
                + "1. Student clicks \"Submit\" on assignment in student-list.html\n"
                + "2. Form with enctype=\"multipart/form-data\" POSTs to /student/assignments/submit/{id}\n"
                + "3. StudentController.submitAssignment() receives MultipartFile\n"
                + "4. Original filename is sanitized (UUID prefix to avoid collisions)\n"
                + "5. File saved to uploads/assignments/ directory on server filesystem\n"
                + "6. File path stored in Assignment.submissionFile field in database\n"
                + "7. Assignment.status changed to \"SUBMITTED\"\n\n"
                + "Teacher downloads submission:\n"
                + "1. GET /student/assignments/download/{id}\n"
                + "2. StudentController reads the file path from Assignment entity\n"
                + "3. Returns file as ResponseEntity<Resource> with Content-Disposition header\n", bodyFont));

        document.add(new Paragraph("Q11. How is pagination and search implemented?", headingFont));
        document.add(new Paragraph("Pagination:\n"
                + "• Spring Data Pageable interface: page (0-indexed) + size parameters\n"
                + "• Repository methods return Page<T> instead of List<T>\n"
                + "• Controller extracts page/size from @RequestParam with defaults\n"
                + "• Thymeleaf renders Previous/Next buttons and page numbers\n"
                + "• Example: /teacher/assignments?page=0&size=10\n\n"
                + "Search/Filter:\n"
                + "• Custom @Query JPQL with LIKE CONCAT('%', :search, '%') for partial matching\n"
                + "• Optional parameters (IS NULL check in WHERE clause)\n"
                + "• Example from AssignmentRepository:\n"
                + "   @Query(\"SELECT a FROM Assignment a WHERE \"\n"
                + "     + \"(:search IS NULL OR LOWER(a.title) LIKE LOWER(CONCAT('%', :search, '%')))\"\n"
                + "     + \"AND (:status IS NULL OR a.status = :status) \"\n"
                + "     + \"AND (:subjectId IS NULL OR a.subject.id = :subjectId) \"\n"
                + "     + \"AND (:teacherId IS NULL OR a.createdBy.id = :teacherId)\")\n"
                + "• Controller passes null for unfiltered parameters\n"
                + "• Thymeleaf preserves filter values in form inputs via th:value\n", bodyFont));

        document.add(new Paragraph("Q12. How does Google Classroom integration work technically?", headingFont));
        document.add(new Paragraph("OAuth2 Flow:\n"
                + "1. SecurityConfig enables .oauth2Client(withDefaults())\n"
                + "2. User clicks \"Connect Google Classroom\" → redirected to Google consent screen\n"
                + "3. User authorizes → Google sends authorization code to /login/oauth2/code/google\n"
                + "4. Spring Security exchanges code for access+refresh tokens\n"
                + "5. Token stored in OAuth2AuthorizedClientService (in-memory by default)\n\n"
                + "GoogleClassroomService.syncAssignments(User) flow:\n"
                + "1. Loads OAuth2AuthorizedClient for the authenticated user\n"
                + "2. Gets access token from authorized client\n"
                + "3. Calls Google Classroom REST API:\n"
                + "   - GET https://classroom.googleapis.com/v1/courses → list courses\n"
                + "   - For each course: GET /v1/courses/{courseId}/courseWork → list assignments\n"
                + "4. Maps Google course to local Subject (matches by name/subjectCode similarity)\n"
                + "5. Creates Assignment entities with:\n"
                + "   - source = \"GOOGLE_CLASSROOM\"\n"
                + "   - externalId = Google's assignment ID (for deduplication)\n"
                + "   - title, description, dueDate from Google coursework\n"
                + "6. Deduplication: Before creating, checks findByExternalId() — skips if exists\n"
                + "7. Logs sync result in ClassroomSyncLog (SUCCESS/FAILED with counts)\n\n"
                + "Scopes requested:\n"
                + "• classroom.courses.readonly\n"
                + "• classroom.coursework.students\n", bodyFont));

        document.add(new Paragraph("Q13. How are PDF and Excel reports generated?", headingFont));
        document.add(new Paragraph("PDF Generation (OpenPDF library):\n"
                + "• Dependency: com.github.librepdf:openpdf:2.0.3\n"
                + "• Document doc = new Document(PageSize.A4); PdfWriter.getInstance(doc, outputStream)\n"
                + "• PdfPTable for tabular data with styled PdfPCell (background colors, padding)\n"
                + "• Font customization: HELVETICA, COURRIER with size, bold, color\n"
                + "• Content-Disposition header for browser download\n"
                + "• Two reports: Attendance (Student, Email, %) and Marks (Student, Email, Exams, Avg %)\n\n"
                + "Excel Generation (Apache POI library):\n"
                + "• Dependency: org.apache.poi:poi-ooxml:5.4.0\n"
                + "• XSSFWorkbook for .xlsx format\n"
                + "• XSSFSheet with bold header row (gray background via CellStyle)\n"
                + "• Data rows with proper cell types (numeric for percentages)\n"
                + "• Auto-size columns for readability\n"
                + "• ResponseEntity<byte[]> with proper Content-Type (application/vnd.openxmlformats-officedocument.spreadsheetml.sheet)\n"
                + "• Three reports: Attendance, Marks, Assignments\n", bodyFont));

        document.add(new Paragraph("\nQ14. What is the project structure and file organization?", headingFont));
        document.add(new Paragraph("Standard Maven project structure:\n"
                + "VidyarthiSathi/\n"
                + "├── pom.xml                           — Maven build file with all dependencies\n"
                + "├── .env                              — Google OAuth2 credentials (not committed)\n"
                + "├── src/main/java/com/krishna/vidyarthisathi/\n"
                + "│   ├── VidyarthiSathiApplication.java  — @SpringBootApplication entry point\n"
                + "│   ├── config/                        — SecurityConfig, DataInitializer\n"
                + "│   ├── controller/                    — 16 controllers handling HTTP requests\n"
                + "│   ├── dto/                           — 3 DTOs with Jakarta validation\n"
                + "│   ├── entity/                        — 13 JPA entities\n"
                + "│   ├── repository/                    — 13 JPA repository interfaces\n"
                + "│   ├── service/                       — Service interfaces + implementations\n"
                + "├── src/main/resources/\n"
                + "│   ├── application.properties         — All configuration (DB, upload, OAuth2)\n"
                + "│   ├── static/css/style.css           — Custom CSS (~200 lines)\n"
                + "│   ├── templates/                     — 38 Thymeleaf HTML templates\n"
                + "│   │   ├── fragments/                 — Reusable: head, navbar, sidebar, footer\n"
                + "│   │   ├── dashboard/                 — Role-specific dashboards\n"
                + "│   │   ├── subjects/                  — 5 templates (CRUD + student view)\n"
                + "│   │   ├── assignments/               — 3 templates\n"
                + "│   │   ├── attendance/                — 2 templates\n"
                + "│   │   ├── exams/                     — 4 templates\n"
                + "│   │   ├── notices/                   — 3 templates\n"
                + "│   │   ├── timetable/                 — 3 templates\n"
                + "│   │   ├── materials/                 — 3 templates\n"
                + "│   │   ├── reports/                   — 4 templates\n"
                + "│   │   ├── classroom/                 — 1 template\n"
                + "│   │   ├── index.html, login.html, register.html\n"
                + "│   └── uploads/assignments/           — Student submission files directory\n", bodyFont));

        document.add(new Paragraph("\nQ15. Explain the Entity-Relationship (Database Design)", headingFont));
        document.add(new Paragraph("Key relationships between entities:\n\n"
                + "User (1) ──── (1) StudentProfile      — One user has one student profile\n"
                + "User (1) ──── (1) TeacherProfile      — One user has one teacher profile\n"
                + "User (1) ──── (*) Attendance           — One student can have many attendance records\n"
                + "User (1) ──── (*) Mark                — One student can have many marks\n"
                + "User (1) ──── (*) Assignment (createdBy) — Teacher creates many assignments\n"
                + "User (1) ──── (*) Assignment (assignedTo) — Student assigned many assignments\n"
                + "Subject (1) ──── (*) Assignment       — One subject can have many assignments\n"
                + "Subject (1) ──── (*) Attendance        — One subject has many attendance records\n"
                + "Subject (1) ──── (*) Exam              — One subject can have many exams\n"
                + "Subject (1) ──── (*) TimetableEntry   — One subject can appear many times in timetable\n"
                + "Subject (*) ──── (1) User (faculty)    — Many subjects assigned to one faculty\n"
                + "Exam (1) ──── (*) Mark                — One exam has many marks (one per student)\n"
                + "User (1) ──── (*) ClassroomSyncLog    — One user can have many sync logs\n\n"
                + "Referential integrity is enforced by foreign keys (JPA @JoinColumn)\n"
                + "FetchType.LAZY used on all @ManyToOne to avoid N+1 queries\n", bodyFont));

        document.add(new Paragraph("\nQ16. What design patterns are used in this project?", headingFont));
        document.add(new Paragraph("1. MVC (Model-View-Controller): \n"
                + "   The entire web layer follows MVC. Controllers handle requests, \n"
                + "   Services contain business logic, Views render HTML via Thymeleaf.\n\n"
                + "2. Repository Pattern: \n"
                + "   Spring Data JPA repositories abstract database access. \n"
                + "   Custom @Query methods encapsulate complex JPQL.\n\n"
                + "3. Dependency Injection (DI): \n"
                + "   Spring's @Autowired constructor injection. Dependencies are \n"
                + "   injected via constructor parameters, not instantiated manually.\n\n"
                + "4. Service Layer Pattern: \n"
                + "   Business logic is in Service classes, not in Controllers. \n"
                + "   Controllers only handle HTTP concerns, Services handle logic.\n\n"
                + "5. DTO (Data Transfer Object) Pattern: \n"
                + "   UserRegistrationDto, SubjectDto, AssignmentDto separate form \n"
                + "   data from entity models. Includes Jakarta Bean Validation annotations.\n\n"
                + "6. Template Method Pattern (via fragments): \n"
                + "   Thymeleaf fragments (head, navbar, sidebar, footer) provide \n"
                + "   reusable layout components across all pages.\n\n"
                + "7. Singleton Pattern (Spring Beans): \n"
                + "   All @Service, @Repository, @Controller beans are singletons \n"
                + "   by default (one instance per Spring context).\n", bodyFont));

        document.add(new Paragraph("\n--- End of Viva Preparation Guide ---\n",
                new Font(Font.HELVETICA, 10, Font.ITALIC)));
    }

    private void addTable(Document document, String[][] data, Font bodyFont, Font headerFont) throws DocumentException {
        PdfPTable table = new PdfPTable(data[0].length);
        table.setWidthPercentage(100);
        table.setSpacingBefore(5);
        table.setSpacingAfter(5);

        for (String header : data[0]) {
            PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
            cell.setBackgroundColor(new Color(0, 51, 102));
            cell.setPadding(5);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }

        for (int i = 1; i < data.length; i++) {
            for (String value : data[i]) {
                PdfPCell cell = new PdfPCell(new Phrase(value, bodyFont));
                cell.setPadding(4);
                table.addCell(cell);
            }
        }

        document.add(table);
    }
}
