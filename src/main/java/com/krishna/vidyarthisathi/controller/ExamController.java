package com.krishna.vidyarthisathi.controller;

import com.krishna.vidyarthisathi.entity.*;
import com.krishna.vidyarthisathi.repository.UserRepository;
import com.krishna.vidyarthisathi.service.ExamService;
import com.krishna.vidyarthisathi.service.SubjectService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;
import java.util.stream.Collectors;

@Controller
public class ExamController {

    private final ExamService examService;
    private final SubjectService subjectService;
    private final UserRepository userRepository;

    public ExamController(ExamService examService,
                          SubjectService subjectService,
                          UserRepository userRepository) {
        this.examService = examService;
        this.subjectService = subjectService;
        this.userRepository = userRepository;
    }

    @GetMapping("/teacher/exams")
    public String listExams(@RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "10") int size,
                            @RequestParam(required = false) String search,
                            @RequestParam(required = false) Integer semester,
                            @AuthenticationPrincipal User teacher,
                            Model model) {
        Page<Exam> examPage = examService.searchExams(search, semester,
                PageRequest.of(page, size, Sort.by("examDate").descending()));

        model.addAttribute("exams", examPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", examPage.getTotalPages());
        model.addAttribute("search", search);
        model.addAttribute("selectedSemester", semester);
        model.addAttribute("subjects", subjectService.findByFacultyId(teacher.getId()));
        model.addAttribute("pageSize", size);
        return "exams/list";
    }

    @GetMapping("/teacher/exams/new")
    public String showCreateForm(Model model) {
        model.addAttribute("exam", new Exam());
        model.addAttribute("subjects", subjectService.findAll());
        return "exams/form";
    }

    @GetMapping("/teacher/exams/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Exam exam = examService.findById(id)
                .orElseThrow(() -> new RuntimeException("Exam not found"));
        model.addAttribute("exam", exam);
        model.addAttribute("subjects", subjectService.findAll());
        return "exams/form";
    }

    @PostMapping("/teacher/exams/save")
    public String saveExam(@ModelAttribute Exam exam,
                           @AuthenticationPrincipal User teacher,
                           RedirectAttributes redirectAttributes) {
        if (exam.getId() == null) {
            examService.createExam(exam);
        } else {
            examService.updateExam(exam.getId(), exam);
        }
        redirectAttributes.addFlashAttribute("success", "Exam saved");
        return "redirect:/teacher/exams";
    }

    @GetMapping("/teacher/exams/delete/{id}")
    public String deleteExam(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        examService.deleteExam(id);
        redirectAttributes.addFlashAttribute("success", "Exam deleted");
        return "redirect:/teacher/exams";
    }

    @GetMapping("/teacher/exams/marks/{examId}")
    public String manageMarks(@PathVariable Long examId, Model model) {
        Exam exam = examService.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));
        List<User> students = userRepository.findAll().stream()
                .filter(u -> u.getRole().getName().equals("ROLE_STUDENT"))
                .toList();
        List<Mark> marks = examService.getMarksForExam(examId);
        Map<Long, Mark> marksMap = marks.stream()
                .collect(Collectors.toMap(m -> m.getStudent().getId(), m -> m));

        model.addAttribute("exam", exam);
        model.addAttribute("students", students);
        model.addAttribute("marks", marks);
        model.addAttribute("marksMap", marksMap);
        return "exams/marks";
    }

    @PostMapping("/teacher/exams/marks/save")
    public String saveMark(@RequestParam Long examId,
                           @RequestParam Long studentId,
                           @RequestParam int obtainedMarks,
                           RedirectAttributes redirectAttributes) {
        examService.addMark(examId, studentId, obtainedMarks);
        redirectAttributes.addFlashAttribute("success", "Marks saved");
        return "redirect:/teacher/exams/marks/" + examId;
    }

    @GetMapping("/student/exams")
    public String studentExams(@AuthenticationPrincipal User student, Model model) {
        List<Exam> exams = examService.findAll();
        List<Mark> marks = examService.getMarksForStudent(student.getId());
        Map<Long, Mark> marksMap = marks.stream()
                .collect(Collectors.toMap(m -> m.getExam().getId(), m -> m));
        model.addAttribute("exams", exams);
        model.addAttribute("marksMap", marksMap);
        return "exams/student-list";
    }
}
