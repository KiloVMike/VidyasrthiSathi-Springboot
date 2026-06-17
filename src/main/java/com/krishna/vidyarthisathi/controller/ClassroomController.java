package com.krishna.vidyarthisathi.controller;

import com.krishna.vidyarthisathi.entity.User;
import com.krishna.vidyarthisathi.service.GoogleClassroomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/classroom")
public class ClassroomController {

    @Autowired
    private GoogleClassroomService classroomService;

    @GetMapping
    public String status(@AuthenticationPrincipal User user, Model model) {
        model.addAttribute("connected", classroomService.isConnected(user));
        model.addAttribute("lastSync", classroomService.getLastSync(user));
        model.addAttribute("syncHistory", classroomService.getSyncHistory(user));
        return "classroom/status";
    }

    @PostMapping("/sync")
    public String sync(@AuthenticationPrincipal User user, RedirectAttributes redirectAttributes) {
        classroomService.syncAssignments(user);
        redirectAttributes.addFlashAttribute("success", "Google Classroom sync completed!");
        return "redirect:/classroom";
    }
}
