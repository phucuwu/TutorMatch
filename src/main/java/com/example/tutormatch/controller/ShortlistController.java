package com.example.tutormatch.controller;

import com.example.tutormatch.service.MatchingService;
import com.example.tutormatch.service.ShortlistService;
import java.security.Principal;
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
        return "student/saved";
    }

    @PostMapping("/{id}")
    String save(@PathVariable Long id, Principal principal) {
        shortlist.save(principal.getName(), id);
        return "redirect:/student/saved";
    }

    @PostMapping("/{id}/remove")
    String remove(@PathVariable Long id, Principal principal) {
        shortlist.remove(principal.getName(), id);
        return "redirect:/student/saved";
    }
}
