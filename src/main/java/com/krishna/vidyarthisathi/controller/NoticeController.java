package com.krishna.vidyarthisathi.controller;

import com.krishna.vidyarthisathi.entity.Notice;
import com.krishna.vidyarthisathi.entity.User;
import com.krishna.vidyarthisathi.service.NoticeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class NoticeController {

    private final NoticeService noticeService;

    public NoticeController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }

    @GetMapping({"/admin/notices", "/teacher/notices"})
    public String listNotices(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size,
                              @RequestParam(required = false) String search,
                              @RequestParam(required = false) String category,
                              Model model) {
        Page<Notice> noticePage = noticeService.searchNotices(search, category,
                PageRequest.of(page, size, Sort.by("postedDate").descending()));

        model.addAttribute("notices", noticePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", noticePage.getTotalPages());
        model.addAttribute("search", search);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("pageSize", size);
        return "notices/list";
    }

    @GetMapping({"/admin/notices/new", "/teacher/notices/new"})
    public String showCreateForm(Model model) {
        model.addAttribute("notice", new Notice());
        return "notices/form";
    }

    @GetMapping({"/admin/notices/edit/{id}", "/teacher/notices/edit/{id}"})
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("notice", noticeService.findById(id)
                .orElseThrow(() -> new RuntimeException("Notice not found")));
        return "notices/form";
    }

    @PostMapping({"/admin/notices/save", "/teacher/notices/save"})
    public String saveNotice(@ModelAttribute Notice notice,
                              @AuthenticationPrincipal User user,
                              RedirectAttributes redirectAttributes) {
        if (notice.getId() == null) {
            notice.setPostedBy(user);
            noticeService.createNotice(notice);
        } else {
            noticeService.updateNotice(notice.getId(), notice);
        }
        redirectAttributes.addFlashAttribute("success", "Notice saved");
        return "redirect:/teacher/notices";
    }

    @GetMapping({"/admin/notices/delete/{id}", "/teacher/notices/delete/{id}"})
    public String deleteNotice(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        noticeService.deleteNotice(id);
        redirectAttributes.addFlashAttribute("success", "Notice deleted");
        return "redirect:/teacher/notices";
    }

    @GetMapping("/student/notices")
    public String studentNotices(@RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "10") int size,
                                 @RequestParam(required = false) String search,
                                 @RequestParam(required = false) String category,
                                 Model model) {
        Page<Notice> noticePage = noticeService.searchNotices(search, category,
                PageRequest.of(page, size, Sort.by("postedDate").descending()));

        model.addAttribute("notices", noticePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", noticePage.getTotalPages());
        model.addAttribute("search", search);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("pageSize", size);
        return "notices/student-list";
    }
}
