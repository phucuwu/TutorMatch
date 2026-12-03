package com.example.tutormatch.controller;

import com.example.tutormatch.classroom.ClassroomService;
import com.example.tutormatch.dto.SearchForm;
import com.example.tutormatch.service.MatchingService;
import com.example.tutormatch.service.ShortlistService;
import java.security.Principal;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/student/saved")
public class ShortlistController {
    private static final int MIN_HOURS = 1;
    private static final int MAX_HOURS = 20;
    private static final int DEFAULT_HOURS = 2;

    private final ShortlistService shortlist;
    private final MatchingService matching;
    private final ClassroomService classroom;

    @GetMapping
    String list(Principal principal, @RequestParam(required = false) Integer weeklyHours, Model model) {
        int hours = weeklyHours == null ? DEFAULT_HOURS : weeklyHours;
        if (!validHours(hours)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Số giờ học mỗi tuần phải từ %d đến %d.".formatted(MIN_HOURS, MAX_HOURS));
        }
        model.addAttribute("weeklyHours", hours);
        model.addAttribute("minHours", MIN_HOURS);
        model.addAttribute("maxHours", MAX_HOURS);
        var tutors = matching.saved(principal.getName());
        model.addAttribute("tutors", tutors);
        model.addAttribute("ratings", classroom.ratings(tutors.keySet()));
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

    private boolean validHours(int hours) {
        return hours >= MIN_HOURS && hours <= MAX_HOURS;
    }

    private String returnToList(Integer weeklyHours, RedirectAttributes redirect) {
        if (weeklyHours != null && validHours(weeklyHours)) {
            redirect.addAttribute("weeklyHours", weeklyHours);
        }
        return "redirect:/student/saved";
    }
}
