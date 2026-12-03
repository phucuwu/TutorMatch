package com.example.tutormatch.controller;

import java.util.List;
import java.util.Map;
import com.example.tutormatch.service.MatchingService;
import com.example.tutormatch.service.ShortlistService;
import java.security.Principal;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/student/saved")
public class ShortlistController {
    private final ShortlistService shortlist;
    private final MatchingService matching;

    @GetMapping
    String list(Principal principal, Model model) {
        model.addAttribute("tutors", matching.saved(principal.getName()));
        model.addAttribute("unavailable", shortlist.unavailableCount(principal.getName()));
        return "student/saved";
    }

    @PostMapping("/{id}")
    String save(@PathVariable Long id, @RequestParam(required = false) String offering,
                Principal principal, RedirectAttributes redirect) {
        shortlist.save(principal.getName(), id);
        if (offering != null && !offering.isBlank()) {
            redirect.addAttribute("offering", offering);
        }
        redirect.addFlashAttribute("justSaved", true);
        return "redirect:/tutors/" + id;
    }

    @PostMapping("/{id}/from-search")
    String saveFromSearch(@PathVariable Long id, Principal principal, @RequestParam Map<String, String> filters,
                          RedirectAttributes redirect) {
        shortlist.save(principal.getName(), id);
        for (String key : List.of("subjectId", "level", "mode", "minRate", "maxRate", "city")) {
            String value = filters.get(key);
            if (value != null && !value.isBlank()) {
                redirect.addAttribute(key, value);
            }
        }
        return "redirect:/student/search";
    }

    @PostMapping("/clear-unavailable")
    String clearUnavailable(Principal principal, RedirectAttributes redirect) {
        shortlist.clearUnavailable(principal.getName());
        redirect.addFlashAttribute("notice", "Đã bỏ lưu các hồ sơ không công khai.");
        return "redirect:/student/saved";
    }

    @PostMapping("/{id}/remove")
    String remove(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        shortlist.remove(principal.getName(), id);
        redirect.addFlashAttribute("notice", "Đã bỏ lưu gia sư.");
        return "redirect:/student/saved";
    }
}
