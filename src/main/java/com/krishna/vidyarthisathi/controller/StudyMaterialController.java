package com.krishna.vidyarthisathi.controller;

import com.krishna.vidyarthisathi.entity.StudyMaterial;
import com.krishna.vidyarthisathi.entity.User;
import com.krishna.vidyarthisathi.service.StudyMaterialService;
import com.krishna.vidyarthisathi.service.SubjectService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class StudyMaterialController {

    private final StudyMaterialService studyMaterialService;
    private final SubjectService subjectService;

    public StudyMaterialController(StudyMaterialService studyMaterialService,
                                   SubjectService subjectService) {
        this.studyMaterialService = studyMaterialService;
        this.subjectService = subjectService;
    }

    @GetMapping("/teacher/materials")
    public String listMaterials(@RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "10") int size,
                                @RequestParam(required = false) String search,
                                @RequestParam(required = false) Long subjectId,
                                Model model) {
        Page<StudyMaterial> materialPage = studyMaterialService.searchMaterials(search, subjectId,
                PageRequest.of(page, size, Sort.by("uploadDate").descending()));

        model.addAttribute("materials", materialPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", materialPage.getTotalPages());
        model.addAttribute("search", search);
        model.addAttribute("selectedSubjectId", subjectId);
        model.addAttribute("subjects", subjectService.findAll());
        model.addAttribute("pageSize", size);
        return "materials/list";
    }

    @GetMapping("/teacher/materials/new")
    public String showCreateForm(Model model) {
        model.addAttribute("material", new StudyMaterial());
        model.addAttribute("subjects", subjectService.findAll());
        return "materials/form";
    }

    @GetMapping("/teacher/materials/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("material", studyMaterialService.findById(id)
                .orElseThrow(() -> new RuntimeException("Material not found")));
        model.addAttribute("subjects", subjectService.findAll());
        return "materials/form";
    }

    @PostMapping("/teacher/materials/save")
    public String saveMaterial(@ModelAttribute StudyMaterial material,
                               @AuthenticationPrincipal User teacher,
                               RedirectAttributes redirectAttributes) {
        if (material.getId() == null) {
            material.setUploadedBy(teacher);
            studyMaterialService.createMaterial(material);
        } else {
            studyMaterialService.updateMaterial(material.getId(), material);
        }
        redirectAttributes.addFlashAttribute("success", "Material saved");
        return "redirect:/teacher/materials";
    }

    @GetMapping("/teacher/materials/delete/{id}")
    public String deleteMaterial(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        studyMaterialService.deleteMaterial(id);
        redirectAttributes.addFlashAttribute("success", "Material deleted");
        return "redirect:/teacher/materials";
    }

    @GetMapping("/student/materials")
    public String studentMaterials(@RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   @RequestParam(required = false) String search,
                                   @RequestParam(required = false) Long subjectId,
                                   Model model) {
        Page<StudyMaterial> materialPage = studyMaterialService.searchMaterials(search, subjectId,
                PageRequest.of(page, size, Sort.by("uploadDate").descending()));

        model.addAttribute("materials", materialPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", materialPage.getTotalPages());
        model.addAttribute("search", search);
        model.addAttribute("selectedSubjectId", subjectId);
        model.addAttribute("subjects", subjectService.findAll());
        model.addAttribute("pageSize", size);
        return "materials/student-list";
    }
}
