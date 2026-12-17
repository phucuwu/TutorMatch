package com.example.tutormatch.controller;
import com.example.tutormatch.dto.ForgotPasswordForm;
import com.example.tutormatch.dto.RegistrationForm;
import com.example.tutormatch.dto.ResetPasswordForm;
import com.example.tutormatch.service.PasswordResetService;
import com.example.tutormatch.service.RegistrationService;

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
    private final PasswordResetService passwordReset;

    public AuthController(RegistrationService registration, PasswordResetService passwordReset) {
        this.registration = registration;
        this.passwordReset = passwordReset;
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordForm(Model model) {
        model.addAttribute("form", new ForgotPasswordForm());
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String requestPasswordReset(@Valid @ModelAttribute("form") ForgotPasswordForm form, BindingResult errors) {
        if (errors.hasErrors()) {
            return "auth/forgot-password";
        }
        passwordReset.requestReset(form.getEmail());
        return "redirect:/forgot-password?sent";
    }

    @GetMapping("/reset-password")
    public String resetPasswordForm(@RequestParam(required = false) String token, Model model) {
        ResetPasswordForm form = new ResetPasswordForm();
        form.setToken(token);
        model.addAttribute("form", form);
        return "auth/reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(@Valid @ModelAttribute("form") ResetPasswordForm form, BindingResult errors) {
        validatePasswordByteLength(form.getPassword(), errors);
        if (!errors.hasFieldErrors("password") && !errors.hasFieldErrors("confirmPassword")
                && !form.getPassword().equals(form.getConfirmPassword())) {
            errors.rejectValue("confirmPassword", "mismatch", "Mật khẩu xác nhận không khớp.");
        }
        if (errors.hasErrors()) {
            return "auth/reset-password";
        }
        if (!passwordReset.resetPassword(form.getToken(), form.getPassword())) {
            errors.reject("invalid", "Liên kết đặt lại mật khẩu không hợp lệ hoặc đã hết hạn.");
            return "auth/reset-password";
        }
        return "redirect:/login?reset";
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
        validatePasswordByteLength(form.getPassword(), errors);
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

    private void validatePasswordByteLength(String password, BindingResult errors) {
        if (!errors.hasFieldErrors("password") && password.getBytes(StandardCharsets.UTF_8).length > 72) {
            errors.rejectValue("password", "length", "Mật khẩu tối đa 72 byte.");
        }
    }

}
