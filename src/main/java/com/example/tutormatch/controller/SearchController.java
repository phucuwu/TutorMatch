package com.example.tutormatch.controller;

import com.example.tutormatch.classroom.ClassroomService;
import com.example.tutormatch.dto.SearchForm;
import com.example.tutormatch.service.SubjectCatalog;
import com.example.tutormatch.service.MatchingService;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class SearchController {
    private final MatchingService matching;
    private final ClassroomService classroom;
    private final SubjectCatalog subjects;
    private final Validator validator;

    @GetMapping({"/student/search", "/tutors"})
    public String search(@ModelAttribute("form") SearchForm form, BindingResult errors,
                         HttpServletRequest request, Model model) {
        model.addAttribute("subjects", subjects.all());
        validator.validate(form).forEach(v -> errors.rejectValue(v.getPropertyPath().toString(), "invalid", v.getMessage()));
        if (form.getMinRate() != null && form.getMaxRate() != null && form.getMinRate().compareTo(form.getMaxRate()) > 0)
            errors.rejectValue("maxRate", "range", "Học phí tối đa phải bằng hoặc cao hơn mức tối thiểu.");
        if (!errors.hasErrors()) {
            var results = matching.search(form);
            var ratings = classroom.ratings(results.keySet());
            boolean weighted = "weighted".equals(form.getSort());
            if (weighted || "rating".equals(form.getSort())) {
                var entries = new java.util.ArrayList<>(results.entrySet());
                entries.sort(java.util.Comparator.comparingDouble(entry -> {
                    var rating = ratings.get(entry.getKey().getId());
                    if (rating == null) return 0.0;
                    return weighted ? -rating.weightedScore() : -rating.average();
                }));
                results = new java.util.LinkedHashMap<>();
                for (var entry : entries) results.put(entry.getKey(), entry.getValue());
            }
            model.addAttribute("results", results);
            model.addAttribute("ratings", ratings);
        }
        if (request.isUserInRole("STUDENT")) {
            model.addAttribute("savedIds", matching.savedIds(request.getUserPrincipal().getName()));
        }
        model.addAttribute("invalidSearch", errors.hasErrors());
        return "student/search";
    }
}
