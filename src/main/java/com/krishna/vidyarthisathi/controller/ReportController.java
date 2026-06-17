package com.krishna.vidyarthisathi.controller;

import com.krishna.vidyarthisathi.entity.*;
import com.krishna.vidyarthisathi.repository.UserRepository;
import com.krishna.vidyarthisathi.service.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final UserService userService;
    private final SubjectService subjectService;
    private final AttendanceService attendanceService;
    private final ExamService examService;
    private final AssignmentService assignmentService;
    private final UserRepository userRepository;
    private final NoticeService noticeService;

    public ReportController(UserService userService,
                            SubjectService subjectService,
                            AttendanceService attendanceService,
                            ExamService examService,
                            AssignmentService assignmentService,
                            UserRepository userRepository,
                            NoticeService noticeService) {
        this.userService = userService;
        this.subjectService = subjectService;
        this.attendanceService = attendanceService;
        this.examService = examService;
        this.assignmentService = assignmentService;
        this.userRepository = userRepository;
        this.noticeService = noticeService;
    }

    @GetMapping("/admin")
    public String adminStats(Model model) {
        long students = userService.countByRoleName("ROLE_STUDENT");
        long teachers = userService.countByRoleName("ROLE_TEACHER");
        long subjects = subjectService.count();
        long assignments = assignmentService.count();
        long notices = noticeService.count();
        long exams = examService.count();

        model.addAttribute("studentCount", students);
        model.addAttribute("teacherCount", teachers);
        model.addAttribute("subjectCount", subjects);
        model.addAttribute("assignmentCount", assignments);
        model.addAttribute("noticeCount", notices);
        model.addAttribute("examCount", exams);
        return "reports/admin-stats";
    }

    @GetMapping("/attendance")
    public String attendanceReport(Model model) {
        List<User> students = userRepository.findAll().stream()
                .filter(u -> u.getRole().getName().equals("ROLE_STUDENT"))
                .toList();

        List<Map<String, Object>> reportData = students.stream().map(s -> {
            double pct = attendanceService.getStudentAttendancePercentage(s.getId());
            return Map.<String, Object>of(
                "name", s.getFullName(),
                "email", s.getEmail(),
                "percentage", pct
            );
        }).collect(Collectors.toList());

        model.addAttribute("data", reportData);
        return "reports/attendance";
    }

    @GetMapping("/assignments")
    public String assignmentReport(Model model) {
        List<User> students = userRepository.findAll().stream()
                .filter(u -> u.getRole().getName().equals("ROLE_STUDENT"))
                .toList();

        List<Map<String, Object>> reportData = students.stream().map(s -> {
            long pending = assignmentService.countByStudentIdAndStatus(s.getId(), "PENDING");
            long completed = assignmentService.countByStudentIdAndStatus(s.getId(), "COMPLETED");
            return Map.<String, Object>of(
                "name", s.getFullName(),
                "email", s.getEmail(),
                "pending", pending,
                "completed", completed
            );
        }).collect(Collectors.toList());

        model.addAttribute("data", reportData);
        return "reports/assignments";
    }

    @GetMapping("/marks")
    public String marksReport(Model model) {
        List<Mark> allMarks = examService.getMarksForStudent(0L);
        List<User> students = userRepository.findAll().stream()
                .filter(u -> u.getRole().getName().equals("ROLE_STUDENT"))
                .toList();

        List<Map<String, Object>> reportData = students.stream().map(s -> {
            List<Mark> marks = examService.getMarksForStudent(s.getId());
            double avg = marks.stream()
                    .mapToDouble(m -> (double) m.getObtainedMarks() / m.getExam().getMaxMarks() * 100)
                    .average().orElse(0.0);
            return Map.<String, Object>of(
                "name", s.getFullName(),
                "email", s.getEmail(),
                "totalExams", marks.size(),
                "averagePercentage", Math.round(avg * 100.0) / 100.0
            );
        }).collect(Collectors.toList());

        model.addAttribute("data", reportData);
        return "reports/marks";
    }
}
