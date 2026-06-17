package com.krishna.vidyarthisathi.controller;

import com.krishna.vidyarthisathi.entity.Assignment;
import com.krishna.vidyarthisathi.entity.User;
import com.krishna.vidyarthisathi.service.AssignmentService;
import com.krishna.vidyarthisathi.service.SubjectService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final AssignmentService assignmentService;
    private final SubjectService subjectService;

    @Value("${app.upload.dir}")
    private String uploadDir;

    public StudentController(AssignmentService assignmentService, SubjectService subjectService) {
        this.assignmentService = assignmentService;
        this.subjectService = subjectService;
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(Paths.get(uploadDir));
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory", e);
        }
    }

    @GetMapping("/assignments")
    public String listAssignments(@RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  @RequestParam(required = false) String search,
                                  @RequestParam(required = false) String status,
                                  @RequestParam(required = false) Long subjectId,
                                  @AuthenticationPrincipal User student,
                                  Model model) {
        Page<Assignment> assignmentPage = assignmentService.findStudentAssignments(
                student.getId(), search, status, subjectId,
                PageRequest.of(page, size, Sort.by("dueDate").ascending()));

        model.addAttribute("assignments", assignmentPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", assignmentPage.getTotalPages());
        model.addAttribute("totalItems", assignmentPage.getTotalElements());
        model.addAttribute("search", search);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedSubjectId", subjectId);
        model.addAttribute("subjects", subjectService.findAll());
        model.addAttribute("pageSize", size);
        return "assignments/student-list";
    }

    @PostMapping("/assignments/submit/{id}")
    public String submitAssignment(@PathVariable Long id,
                                   @RequestParam("file") MultipartFile file,
                                   @AuthenticationPrincipal User user,
                                   RedirectAttributes redirectAttributes) {
        try {
            String filename = id + "_" + System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = Paths.get(uploadDir, filename);
            Files.copy(file.getInputStream(), filePath);
            assignmentService.submitAssignment(id, filename);
            redirectAttributes.addFlashAttribute("success", "Assignment submitted successfully!");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "File upload failed: " + e.getMessage());
        }
        return "redirect:/student/assignments";
    }

    @GetMapping("/assignments/download/{id}")
    public ResponseEntity<byte[]> downloadSubmission(@PathVariable Long id) {
        Assignment a = assignmentService.findById(id)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));
        String filename = a.getSubmissionFile();
        if (filename == null) {
            return ResponseEntity.notFound().build();
        }
        try {
            Path filePath = Paths.get(uploadDir, filename);
            byte[] data = Files.readAllBytes(filePath);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .body(data);
        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
