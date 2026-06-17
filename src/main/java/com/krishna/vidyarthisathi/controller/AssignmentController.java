package com.krishna.vidyarthisathi.controller;

import com.krishna.vidyarthisathi.dto.AssignmentDto;
import com.krishna.vidyarthisathi.entity.Assignment;
import com.krishna.vidyarthisathi.entity.User;
import com.krishna.vidyarthisathi.repository.UserRepository;
import com.krishna.vidyarthisathi.service.AssignmentService;
import com.krishna.vidyarthisathi.service.SubjectService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/teacher/assignments")
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final SubjectService subjectService;
    private final UserRepository userRepository;

    public AssignmentController(AssignmentService assignmentService,
                                SubjectService subjectService,
                                UserRepository userRepository) {
        this.assignmentService = assignmentService;
        this.subjectService = subjectService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String listAssignments(@RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  @RequestParam(required = false) String search,
                                  @RequestParam(required = false) String status,
                                  @RequestParam(required = false) Long subjectId,
                                  @AuthenticationPrincipal User teacher,
                                  Model model) {
        Page<Assignment> assignmentPage = assignmentService.searchAssignments(
                search, status, subjectId, teacher.getId(),
                PageRequest.of(page, size, Sort.by("dueDate").descending()));

        model.addAttribute("assignments", assignmentPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", assignmentPage.getTotalPages());
        model.addAttribute("totalItems", assignmentPage.getTotalElements());
        model.addAttribute("search", search);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedSubjectId", subjectId);
        model.addAttribute("subjects", subjectService.findByFacultyId(teacher.getId()));
        model.addAttribute("pageSize", size);
        return "assignments/list";
    }

    @GetMapping("/new")
    public String showCreateForm(@AuthenticationPrincipal User teacher, Model model) {
        model.addAttribute("assignment", new AssignmentDto());
        model.addAttribute("subjects", subjectService.findByFacultyId(teacher.getId()));
        model.addAttribute("students", getStudents());
        return "assignments/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, @AuthenticationPrincipal User teacher, Model model) {
        Assignment assignment = assignmentService.findById(id)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));
        AssignmentDto dto = new AssignmentDto();
        dto.setId(assignment.getId());
        dto.setTitle(assignment.getTitle());
        dto.setDescription(assignment.getDescription());
        dto.setSubjectId(assignment.getSubject().getId());
        dto.setDueDate(assignment.getDueDate());
        dto.setPriority(assignment.getPriority());
        dto.setStatus(assignment.getStatus());
        if (assignment.getAssignedTo() != null) {
            dto.setAssignedToId(assignment.getAssignedTo().getId());
        }
        model.addAttribute("assignment", dto);
        model.addAttribute("subjects", subjectService.findByFacultyId(teacher.getId()));
        model.addAttribute("students", getStudents());
        return "assignments/form";
    }

    @PostMapping("/save")
    public String saveAssignment(@Valid @ModelAttribute("assignment") AssignmentDto dto,
                                 BindingResult result,
                                 @AuthenticationPrincipal User teacher,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {
        if (result.hasErrors()) {
            model.addAttribute("subjects", subjectService.findByFacultyId(teacher.getId()));
            model.addAttribute("students", getStudents());
            return "assignments/form";
        }

        if (dto.getId() == null) {
            assignmentService.createAssignment(dto, teacher.getId());
            redirectAttributes.addFlashAttribute("success", "Assignment created successfully");
        } else {
            assignmentService.updateAssignment(dto.getId(), dto);
            redirectAttributes.addFlashAttribute("success", "Assignment updated successfully");
        }
        return "redirect:/teacher/assignments";
    }

    @GetMapping("/delete/{id}")
    public String deleteAssignment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        assignmentService.deleteAssignment(id);
        redirectAttributes.addFlashAttribute("success", "Assignment deleted successfully");
        return "redirect:/teacher/assignments";
    }

    @PostMapping("/update-status/{id}")
    public String updateStatus(@PathVariable Long id, @RequestParam String status,
                               @RequestParam(defaultValue = "redirect:/student/assignments") String redirectTo,
                               RedirectAttributes redirectAttributes) {
        assignmentService.updateStatus(id, status);
        redirectAttributes.addFlashAttribute("success", "Assignment status updated");
        return "redirect:" + redirectTo;
    }

    private List<User> getStudents() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole().getName().equals("ROLE_STUDENT"))
                .toList();
    }
}
