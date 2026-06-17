package com.krishna.vidyarthisathi.controller;

import com.krishna.vidyarthisathi.dto.UserRegistrationDto;
import com.krishna.vidyarthisathi.entity.StudentProfile;
import com.krishna.vidyarthisathi.entity.User;
import com.krishna.vidyarthisathi.repository.StudentProfileRepository;
import com.krishna.vidyarthisathi.repository.TeacherProfileRepository;
import com.krishna.vidyarthisathi.service.AssignmentService;
import com.krishna.vidyarthisathi.service.AttendanceService;
import com.krishna.vidyarthisathi.service.SubjectService;
import com.krishna.vidyarthisathi.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class AuthController {

    private final UserService userService;
    private final SubjectService subjectService;
    private final AssignmentService assignmentService;
    private final AttendanceService attendanceService;
    private final StudentProfileRepository studentProfileRepository;
    private final TeacherProfileRepository teacherProfileRepository;

    public AuthController(UserService userService,
                          SubjectService subjectService,
                          AssignmentService assignmentService,
                          AttendanceService attendanceService,
                          StudentProfileRepository studentProfileRepository,
                          TeacherProfileRepository teacherProfileRepository) {
        this.userService = userService;
        this.subjectService = subjectService;
        this.assignmentService = assignmentService;
        this.attendanceService = attendanceService;
        this.studentProfileRepository = studentProfileRepository;
        this.teacherProfileRepository = teacherProfileRepository;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new UserRegistrationDto());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") UserRegistrationDto dto,
                               BindingResult result,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "register";
        }

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "error.user", "Passwords do not match");
            return "register";
        }

        if (userService.findByEmail(dto.getEmail()).isPresent()) {
            result.rejectValue("email", "error.user", "Email is already registered");
            return "register";
        }

        userService.register(dto);
        redirectAttributes.addFlashAttribute("success", "Registration successful! Please login.");
        return "redirect:/login";
    }

    // Role-based dashboard redirects

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("studentCount", userService.countByRoleName("ROLE_STUDENT"));
        model.addAttribute("teacherCount", userService.countByRoleName("ROLE_TEACHER"));
        model.addAttribute("subjectCount", subjectService.count());
        return "dashboard/admin";
    }

    @GetMapping("/teacher/dashboard")
    public String teacherDashboard(@AuthenticationPrincipal User teacher, Model model) {
        long subjectsCount = subjectService.findByFacultyId(teacher.getId()).size();
        long assignmentsCount = assignmentService.countByCreatedBy(teacher.getId());
        model.addAttribute("subjectsCount", subjectsCount);
        model.addAttribute("assignmentsCount", assignmentsCount);
        model.addAttribute("studentCount", userService.countByRoleName("ROLE_STUDENT"));
        return "dashboard/teacher";
    }

    @GetMapping("/student/dashboard")
    public String studentDashboard(@AuthenticationPrincipal User student, Model model) {
        Optional<StudentProfile> profileOpt = studentProfileRepository.findByUser(student);
        Integer semester = null;
        if (profileOpt.isPresent()) {
            StudentProfile profile = profileOpt.get();
            semester = profile.getSemester();
            model.addAttribute("semester", semester);
            model.addAttribute("branch", profile.getBranch());
            model.addAttribute("rollNumber", profile.getRollNumber());
        }
        model.addAttribute("studentName", student.getFullName());

        if (semester != null) {
            model.addAttribute("totalSubjects", subjectService.findBySemester(semester).size());
        } else {
            model.addAttribute("totalSubjects", 0);
        }

        long pendingAssignments = assignmentService.countByStudentIdAndStatus(student.getId(), "PENDING");
        long completedAssignments = assignmentService.countByStudentIdAndStatus(student.getId(), "COMPLETED");
        model.addAttribute("pendingAssignments", pendingAssignments);
        model.addAttribute("completedAssignments", completedAssignments);

        double attendancePct = attendanceService.getStudentAttendancePercentage(student.getId());
        model.addAttribute("attendancePercentage", attendancePct);
        return "dashboard/student";
    }
}
