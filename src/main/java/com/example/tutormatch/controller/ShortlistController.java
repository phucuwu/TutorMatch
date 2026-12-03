package com.example.tutormatch.controller;

import com.example.tutormatch.dto.SearchForm;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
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
    String list(Principal principal, @RequestParam(defaultValue = "2") int weeklyHours, Model model) {
        if (weeklyHours < 1 || weeklyHours > 20) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Số giờ học mỗi tuần phải từ 1 đến 20.");
        }
        model.addAttribute("weeklyHours", weeklyHours);
        model.addAttribute("tutors", matching.saved(principal.getName()));
        model.addAttribute("unavailable", shortlist.unavailableCount(principal.getName()));
        return "student/saved";
    }

    @PostMapping("/{id}")
    String save(@PathVariable Long id, @RequestParam(required = false) String offering,
                Principal principal, RedirectAttributes redirect) {
        shortlist.save(principal.getName(), id);
        if (offering != null && offering.matches("[0-9]{1,19}:[A-Z_]{1,16}")) {
            redirect.addAttribute("offering", offering);
        }
        redirect.addFlashAttribute("justSaved", true);
        return "redirect:/tutors/" + id;
    }

    @PostMapping("/{id}/from-search")
    String saveFromSearch(@PathVariable Long id, Principal principal, @RequestParam Map<String, String> filters,
                          RedirectAttributes redirect) {
        shortlist.save(principal.getName(), id);
        for (String key : SearchForm.FILTER_NAMES) {
            String value = filters.get(key);
            if (value != null && !value.isBlank()) {
                redirect.addAttribute(key, value);
            }
        }
        return "redirect:/student/search";
    }

    @PostMapping("/clear-unavailable")
    String clearUnavailable(Principal principal, @RequestParam(required = false) Integer weeklyHours, RedirectAttributes redirect) {
        shortlist.clearUnavailable(principal.getName());
        redirect.addFlashAttribute("notice", "Đã bỏ lưu các hồ sơ không công khai.");
        return returnToList(weeklyHours, redirect);
    }

    @PostMapping("/{id}/remove")
    String remove(@PathVariable Long id, Principal principal, @RequestParam(required = false) Integer weeklyHours, RedirectAttributes redirect) {
        shortlist.remove(principal.getName(), id);
        redirect.addFlashAttribute("notice", "Đã bỏ lưu gia sư.");
        return returnToList(weeklyHours, redirect);
    }

    private String returnToList(Integer weeklyHours, RedirectAttributes redirect) {
        if (weeklyHours != null && weeklyHours >= 1 && weeklyHours <= 20) {
            redirect.addAttribute("weeklyHours", weeklyHours);
        }
        return "redirect:/student/saved";
    }
}
