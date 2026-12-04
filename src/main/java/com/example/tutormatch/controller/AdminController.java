package com.example.tutormatch.controller;
import com.example.tutormatch.service.SubjectCatalog;
import com.example.tutormatch.service.AdminService;
import com.example.tutormatch.service.ReportService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import java.nio.charset.StandardCharsets;
import com.example.tutormatch.exception.AdminRuleException;

import java.security.Principal;

import com.example.tutormatch.entity.ApprovalStatus;
import com.example.tutormatch.entity.BookingStatus;
import com.example.tutormatch.entity.Role;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final AdminService service;

    private final SubjectCatalog catalog;
    private final ReportService reports;

    public AdminController(AdminService service, SubjectCatalog catalog, ReportService reports) {
        this.reports = reports;
        this.catalog = catalog;
        this.service = service;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("overview", service.overview());
        model.addAttribute("bookingStatuses", BookingStatus.values());
        return "admin/dashboard";
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        model.addAttribute("rows", reports.tutorPerformance());
        return "admin/reports";
    }

    @GetMapping("/reports/tutors.csv")
    public ResponseEntity<String> reportCsv() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("bao-cao-gia-su.csv").build().toString())
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(reports.tutorPerformanceCsv());
    }

    @GetMapping("/tutors")
    public String tutors(@RequestParam(required = false) ApprovalStatus status, Model model) {
        model.addAttribute("tutors", service.tutors(status));
        model.addAttribute("statuses", ApprovalStatus.values());
        model.addAttribute("selectedStatus", status);
        return "admin/tutors";
    }

    @GetMapping("/tutors/{id}")
    public String tutorReview(@PathVariable Long id, Model model) {
        AdminService.TutorReview review = service.tutorReview(id);
        if (review == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy hồ sơ gia sư.");
        }
        model.addAttribute("tutor", review.profile());
        model.addAttribute("subjects", review.subjects());
        model.addAttribute("history", review.history());
        return "admin/tutor-review";
    }

    @PostMapping("/tutors/{id}/approve")
    public String approve(@PathVariable Long id, Principal principal, RedirectAttributes flash) {
        return submit("tutors", "Đã duyệt hồ sơ.", flash, () -> service.approve(id, principal.getName()));
    }

    @PostMapping("/tutors/{id}/reject")
    public String reject(@PathVariable Long id, @RequestParam String reason, Principal principal,
                         RedirectAttributes flash) {
        return submit("tutors", "Đã từ chối hồ sơ.", flash, () -> service.reject(id, reason, principal.getName()));
    }

    @GetMapping("/users")
    public String users(@RequestParam(defaultValue = "") String q,
                        @RequestParam(required = false) Role role,
                        @RequestParam(defaultValue = "0") int page,
                        Principal principal, Model model) {
        model.addAttribute("users", service.users(q, role, page));
        model.addAttribute("roles", Role.values());
        model.addAttribute("q", q);
        model.addAttribute("selectedRole", role);
        model.addAttribute("currentEmail", principal.getName());
        return "admin/users";
    }

    @PostMapping("/users/{id}/enabled")
    public String setEnabled(@PathVariable Long id, @RequestParam boolean enabled, Principal principal,
                             RedirectAttributes flash) {
        String message = enabled ? "Đã mở khóa tài khoản." : "Đã khóa tài khoản.";
        return submit("users", message, flash, () -> service.setEnabled(id, enabled, principal.getName()));
    }

    @GetMapping("/subjects")
    public String subjects(Model model) {
        model.addAttribute("subjects", catalog.all());
        return "admin/subjects";
    }

    @PostMapping("/subjects")
    public String addSubject(@RequestParam String name, RedirectAttributes flash) {
        return submit("subjects", "Đã thêm môn học.", flash, () -> service.addSubject(name));
    }

    @PostMapping("/subjects/{id}")
    public String renameSubject(@PathVariable Long id, @RequestParam String name, RedirectAttributes flash) {
        return submit("subjects", "Đã đổi tên môn học.", flash, () -> service.renameSubject(id, name));
    }

    @PostMapping("/subjects/{id}/delete")
    public String deleteSubject(@PathVariable Long id, RedirectAttributes flash) {
        return submit("subjects", "Đã xóa môn học.", flash, () -> service.deleteSubject(id));
    }

    @GetMapping("/bookings")
    public String bookings(@RequestParam(required = false) BookingStatus status,
                           @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("bookings", service.bookings(status, page));
        model.addAttribute("statuses", BookingStatus.values());
        model.addAttribute("selectedStatus", status);
        return "admin/bookings";
    }

    private String submit(String section, String message, RedirectAttributes flash, Runnable action) {
        try {
            action.run();
            flash.addFlashAttribute("success", message);
        } catch (AdminRuleException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
        } catch (DataIntegrityViolationException exception) {
            flash.addFlashAttribute("error", "Dữ liệu bị trùng hoặc đang được sử dụng.");
        }
        return "redirect:/admin/" + section;
    }
}
