package com.example.tutormatch.controller;
import com.example.tutormatch.service.RegistrationService;
import com.example.tutormatch.dto.RegistrationForm;

import com.example.tutormatch.entity.Role;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Controller
public class AuthController {
    private final RegistrationService registration;

    public AuthController(RegistrationService registration) {
        this.registration = registration;
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registrationForm(@RequestParam(defaultValue = "STUDENT") String role, Model model) {
        RegistrationForm form = new RegistrationForm();
        form.setRole("TUTOR".equals(role) ? "TUTOR" : "STUDENT");
        model.addAttribute("form", form);
        return "auth/register";
    }

    @GetMapping("/register/{type}")
    public String registrationShortcut(@PathVariable String type) {
        return switch (type) {
            case "student" -> "redirect:/register";
            case "tutor" -> "redirect:/register?role=TUTOR";
            default -> throw new ResponseStatusException(NOT_FOUND);
        };
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegistrationForm form, BindingResult errors) {
        if (!errors.hasFieldErrors("role") && !"TUTOR".equals(form.getRole()) && !"STUDENT".equals(form.getRole())) {
            errors.rejectValue("role", "invalid", "Chọn loại tài khoản “Tìm gia sư” hoặc “Gia sư”.");
        }
        if (!errors.hasFieldErrors("password") && form.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            errors.rejectValue("password", "length", "Mật khẩu tối đa 72 byte.");
        }
        if (errors.hasErrors()) {
            return "auth/register";
        }
        try {
            registration.register(form, Role.valueOf(form.getRole()));
        } catch (DataIntegrityViolationException exception) {
            errors.rejectValue("email", "duplicate", "Email này đã được đăng ký.");
            return "auth/register";
        }
        return "redirect:/login?registered";
    }

}
