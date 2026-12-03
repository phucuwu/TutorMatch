package com.example.tutormatch.controller;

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

    @PostMapping("/clear-unavailable")
    String clearUnavailable(Principal principal) {
        shortlist.clearUnavailable(principal.getName());
        return "redirect:/student/saved";
    }

    @PostMapping("/{id}/remove")
    String remove(@PathVariable Long id, Principal principal) {
        shortlist.remove(principal.getName(), id);
        return "redirect:/student/saved";
    }
}
