package com.krishna.vidyarthisathi.controller;

import com.krishna.vidyarthisathi.entity.Subject;
import com.krishna.vidyarthisathi.service.SubjectService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/student/subjects")
public class StudentSubjectController {

    private final SubjectService subjectService;

    public StudentSubjectController(SubjectService subjectService) {
        this.subjectService = subjectService;
    }

    @GetMapping
    public String listSubjects(@RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               @RequestParam(required = false) String search,
                               @RequestParam(required = false) Integer semester,
                               Model model) {
        Page<Subject> subjectPage = subjectService.searchSubjects(search, semester,
                PageRequest.of(page, size, Sort.by("semester").ascending()));

        model.addAttribute("subjects", subjectPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", subjectPage.getTotalPages());
        model.addAttribute("totalItems", subjectPage.getTotalElements());
        model.addAttribute("search", search);
        model.addAttribute("semester", semester);
        model.addAttribute("pageSize", size);
        return "subjects/student-list";
    }
}
