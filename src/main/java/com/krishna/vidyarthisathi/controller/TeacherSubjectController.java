package com.krishna.vidyarthisathi.controller;

import com.krishna.vidyarthisathi.dto.SubjectDto;
import com.krishna.vidyarthisathi.entity.Subject;
import com.krishna.vidyarthisathi.entity.User;
import com.krishna.vidyarthisathi.repository.UserRepository;
import com.krishna.vidyarthisathi.service.SubjectService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/teacher/subjects")
public class TeacherSubjectController {

    private final SubjectService subjectService;
    private final UserRepository userRepository;

    public TeacherSubjectController(SubjectService subjectService, UserRepository userRepository) {
        this.subjectService = subjectService;
        this.userRepository = userRepository;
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
        return "subjects/teacher-list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("subject", new SubjectDto());
        model.addAttribute("teachers", getTeachers());
        return "subjects/teacher-form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Subject subject = subjectService.findById(id)
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        SubjectDto dto = new SubjectDto();
        dto.setId(subject.getId());
        dto.setSubjectCode(subject.getSubjectCode());
        dto.setSubjectName(subject.getSubjectName());
        dto.setSemester(subject.getSemester());
        dto.setCredits(subject.getCredits());
        if (subject.getFaculty() != null) {
            dto.setFacultyId(subject.getFaculty().getId());
        }
        model.addAttribute("subject", dto);
        model.addAttribute("teachers", getTeachers());
        return "subjects/teacher-form";
    }

    @PostMapping("/save")
    public String saveSubject(@Valid @ModelAttribute("subject") SubjectDto dto,
                              BindingResult result,
                              RedirectAttributes redirectAttributes,
                              Model model) {
        if (result.hasErrors()) {
            model.addAttribute("teachers", getTeachers());
            return "subjects/teacher-form";
        }

        if (dto.getId() == null) {
            subjectService.createSubject(dto);
            redirectAttributes.addFlashAttribute("success", "Subject created successfully");
        } else {
            subjectService.updateSubject(dto.getId(), dto);
            redirectAttributes.addFlashAttribute("success", "Subject updated successfully");
        }
        return "redirect:/teacher/subjects";
    }

    @GetMapping("/delete/{id}")
    public String deleteSubject(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        subjectService.deleteSubject(id);
        redirectAttributes.addFlashAttribute("success", "Subject deleted successfully");
        return "redirect:/teacher/subjects";
    }

    private List<User> getTeachers() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole().getName().equals("ROLE_TEACHER"))
                .toList();
    }
}
