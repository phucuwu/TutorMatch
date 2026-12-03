package com.example.tutormatch.controller;

import com.example.tutormatch.dto.SearchForm;
import com.example.tutormatch.repository.SubjectRepository;
import com.example.tutormatch.service.MatchingService;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class SearchController {
    private final MatchingService matching;
    private final SubjectRepository subjects;
    private final Validator validator;

    @GetMapping("/student/search")
    public String search(@ModelAttribute("form") SearchForm form, BindingResult errors,
                         @RequestParam(defaultValue="false") boolean submitted, Model model) {
        model.addAttribute("subjects", subjects.findAll(Sort.by("name")));
        if (submitted) {
            validator.validate(form).forEach(v -> errors.rejectValue(v.getPropertyPath().toString(), "invalid", v.getMessage()));
            if (form.getMinRate() != null && form.getMaxRate() != null && form.getMinRate().compareTo(form.getMaxRate()) > 0)
                errors.rejectValue("maxRate", "range", "Học phí tối đa phải bằng hoặc cao hơn mức tối thiểu.");
            if (!errors.hasErrors()) model.addAttribute("results", matching.search(form));
        }
        return "student/search";
    }
}
