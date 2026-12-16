package com.example.tutormatch.controller;

import com.example.tutormatch.dto.SearchForm;
import com.example.tutormatch.service.SubjectCatalog;
import com.example.tutormatch.service.MatchingService;
import com.example.tutormatch.service.HanoiDistricts;
import com.example.tutormatch.service.RatingService;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@Slf4j
@RequiredArgsConstructor
public class SearchController {
    private final MatchingService matching;
    private final SubjectCatalog subjects;
    private final Validator validator;
    private final RatingService ratings;

    @GetMapping({"/student/search", "/tutors"})
    public String search(@ModelAttribute("form") SearchForm form, BindingResult errors,
                         HttpServletRequest request, Model model) {
        model.addAttribute("subjects", subjects.all());
        validator.validate(form).forEach(v -> errors.rejectValue(v.getPropertyPath().toString(), "invalid", v.getMessage()));
        if (form.getMinRate() != null && form.getMaxRate() != null && form.getMinRate().compareTo(form.getMaxRate()) > 0)
            errors.rejectValue("maxRate", "range", "Học phí tối đa phải bằng hoặc cao hơn mức tối thiểu.");
        if (form.getDistrict() != null && !form.getDistrict().isBlank() && !HanoiDistricts.contains(form.getDistrict())) {
            errors.rejectValue("district", "invalid", "Hãy chọn một quận/huyện tại Hà Nội.");
        }
        if (!errors.hasErrors()) {
            var results = matching.search(form);
            if ("home".equals(request.getParameter("source")) && form.getSubjectId() != null && form.getLevel() != null) {
                log.info("Homepage tutor search completed, matches={}", results.tutors().size());
            }
            model.addAttribute("results", results.tutors());
            model.addAttribute("ratings", results.ratings());
            model.addAttribute("trialRatings", ratings.summaries(results.tutors().keySet().stream().map(t -> t.getId()).toList()));
            model.addAttribute("alternatives", results.tutors().isEmpty() ? matching.alternatives(form) : java.util.List.of());
        }
        if (request.isUserInRole("STUDENT")) {
            model.addAttribute("savedIds", matching.savedIds(request.getUserPrincipal().getName()));
        }
        model.addAttribute("invalidSearch", errors.hasErrors());
        return "student/search";
    }
}
