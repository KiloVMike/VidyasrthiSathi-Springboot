package com.krishna.vidyarthisathi.controller;

import com.krishna.vidyarthisathi.entity.Attendance;
import com.krishna.vidyarthisathi.entity.Subject;
import com.krishna.vidyarthisathi.entity.User;
import com.krishna.vidyarthisathi.repository.UserRepository;
import com.krishna.vidyarthisathi.service.AttendanceService;
import com.krishna.vidyarthisathi.service.SubjectService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;
import java.util.stream.Collectors;

@Controller
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final SubjectService subjectService;
    private final UserRepository userRepository;

    public AttendanceController(AttendanceService attendanceService,
                                SubjectService subjectService,
                                UserRepository userRepository) {
        this.attendanceService = attendanceService;
        this.subjectService = subjectService;
        this.userRepository = userRepository;
    }

    @GetMapping("/teacher/attendance")
    public String showAttendancePage(@RequestParam(required = false) Long subjectId,
                                     @AuthenticationPrincipal User teacher,
                                     Model model) {
        List<Subject> subjects = subjectService.findByFacultyId(teacher.getId());
        model.addAttribute("subjects", subjects);

        if (subjectId != null) {
            Subject subject = subjectService.findById(subjectId).orElse(null);
            model.addAttribute("selectedSubject", subject);
            List<User> students = userRepository.findAll().stream()
                    .filter(u -> u.getRole().getName().equals("ROLE_STUDENT"))
                    .toList();
            model.addAttribute("students", students);

            List<Attendance> records = attendanceService.getSubjectAttendance(subjectId);
            model.addAttribute("records", records);
            Map<Long, Attendance> attendanceMap = records.stream()
                    .collect(Collectors.toMap(r -> r.getStudent().getId(), r -> r));
            model.addAttribute("attendanceMap", attendanceMap);
        }
        return "attendance/list";
    }

    @PostMapping("/teacher/attendance/save")
    public String saveAttendance(@RequestParam Long subjectId,
                                 @RequestParam Long studentId,
                                 @RequestParam int totalClasses,
                                 @RequestParam int attendedClasses,
                                 RedirectAttributes redirectAttributes) {
        attendanceService.saveOrUpdate(studentId, subjectId, totalClasses, attendedClasses);
        redirectAttributes.addFlashAttribute("success", "Attendance saved");
        return "redirect:/teacher/attendance?subjectId=" + subjectId;
    }

    @GetMapping("/student/attendance")
    public String studentAttendance(@AuthenticationPrincipal User student, Model model) {
        List<Attendance> records = attendanceService.getStudentAttendance(student.getId());
        double overallPercentage = attendanceService.getStudentAttendancePercentage(student.getId());
        model.addAttribute("records", records);
        model.addAttribute("overallPercentage", overallPercentage);
        return "attendance/student-list";
    }
}
