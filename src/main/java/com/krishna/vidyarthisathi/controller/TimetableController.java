package com.krishna.vidyarthisathi.controller;

import com.krishna.vidyarthisathi.entity.TimetableEntry;
import com.krishna.vidyarthisathi.entity.User;
import com.krishna.vidyarthisathi.repository.UserRepository;
import com.krishna.vidyarthisathi.service.SubjectService;
import com.krishna.vidyarthisathi.service.TimetableService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
public class TimetableController {

    private final TimetableService timetableService;
    private final SubjectService subjectService;
    private final UserRepository userRepository;

    public TimetableController(TimetableService timetableService,
                               SubjectService subjectService,
                               UserRepository userRepository) {
        this.timetableService = timetableService;
        this.subjectService = subjectService;
        this.userRepository = userRepository;
    }

    @GetMapping("/admin/timetable")
    public String manageTimetable(Model model) {
        Map<String, List<TimetableEntry>> schedule = timetableService.getWeeklySchedule();
        model.addAttribute("schedule", schedule);
        model.addAttribute("days", List.of("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY"));
        return "timetable/list";
    }

    @GetMapping("/admin/timetable/new")
    public String showCreateForm(Model model) {
        model.addAttribute("entry", new TimetableEntry());
        model.addAttribute("subjects", subjectService.findAll());
        model.addAttribute("teachers", getTeachers());
        return "timetable/form";
    }

    @GetMapping("/admin/timetable/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("entry", timetableService.findById(id)
                .orElseThrow(() -> new RuntimeException("Entry not found")));
        model.addAttribute("subjects", subjectService.findAll());
        model.addAttribute("teachers", getTeachers());
        return "timetable/form";
    }

    @PostMapping("/admin/timetable/save")
    public String saveEntry(@ModelAttribute TimetableEntry entry,
                            RedirectAttributes redirectAttributes) {
        if (entry.getId() == null) {
            timetableService.createEntry(entry);
        } else {
            timetableService.updateEntry(entry.getId(), entry);
        }
        redirectAttributes.addFlashAttribute("success", "Timetable entry saved");
        return "redirect:/admin/timetable";
    }

    @GetMapping("/admin/timetable/delete/{id}")
    public String deleteEntry(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        timetableService.deleteEntry(id);
        redirectAttributes.addFlashAttribute("success", "Entry deleted");
        return "redirect:/admin/timetable";
    }

    @GetMapping("/student/timetable")
    public String studentTimetable(Model model) {
        Map<String, List<TimetableEntry>> schedule = timetableService.getWeeklySchedule();
        model.addAttribute("schedule", schedule);
        model.addAttribute("days", List.of("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY"));
        return "timetable/student-list";
    }

    private List<User> getTeachers() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole().getName().equals("ROLE_TEACHER"))
                .toList();
    }
}
